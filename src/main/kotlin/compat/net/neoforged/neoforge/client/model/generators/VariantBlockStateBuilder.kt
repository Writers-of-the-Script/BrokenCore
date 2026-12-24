/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")

package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import com.google.common.collect.ImmutableMap
import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.google.gson.JsonObject
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import java.util.*
import java.util.Map
import java.util.function.Function
import java.util.function.Predicate

/**
 * Builder for variant-type blockstates, i.e. non-multipart blockstates. Should
 * not be manually instantiated, instead use
 * [BlockStateProvider.getVariantBuilder].
 *
 *
 * Variants can either be set via
 * [.setModels] or
 * [.addModels], where model(s) can
 * be assigned directly to [partial states][PartialBlockstate], or builder
 * style via [.partialState] and its subsequent methods.
 *
 *
 * This class also provides the convenience methods
 * [.forAllStates] and
 * [.forAllStatesExcept] for cases where the model
 * for each variant can be decided dynamically based on the state's property
 * values.
 *
 * @see BlockStateProvider
 */
class VariantBlockStateBuilder internal constructor(val owner: Block) : IGeneratedBlockState {
    val models: MutableMap<PartialBlockstate, BlockStateProvider.ConfiguredModelList> = linkedMapOf()
    private val coveredStates: MutableSet<BlockState> = hashSetOf()

    override fun toJson(): JsonObject {
        val missingStates: MutableList<BlockState?> =
            Lists.newArrayList(owner.getStateDefinition().getPossibleStates())
        missingStates.removeAll(coveredStates)
        Preconditions.checkState(
            missingStates.isEmpty(),
            "Blockstate for block %s does not cover all states. Missing: %s",
            owner,
            missingStates
        )
        val variants = JsonObject()
        this.models.entries.sortedWith(
            Map.Entry.comparingByKey<PartialBlockstate?, BlockStateProvider.ConfiguredModelList?>(
                PartialBlockstate.comparingByProperties()
            )
        ).forEach { entry ->
            variants.add(
                entry.key.toString(), entry.value.toJSON()
            )
        }
        val main = JsonObject()
        main.add("variants", variants)
        return main
    }

    /**
     * Assign some models to a given [partial state][PartialBlockstate].
     *
     * @param state  The [partial state][PartialBlockstate] for which to add
     * the models
     * @param models A set of models to add to this state
     * @return this builder
     * @throws NullPointerException     if `state` is `null`
     * @throws IllegalArgumentException if `models` is empty
     * @throws IllegalArgumentException if `state`'s owning block differs from
     * the builder's
     * @throws IllegalArgumentException if `state` partially matches another
     * state which has already been configured
     */
    fun addModels(state: PartialBlockstate, vararg models: ConfiguredModel): VariantBlockStateBuilder {
        Preconditions.checkArgument(models.isNotEmpty(), "Cannot set models to empty array")
        Preconditions.checkArgument(
            state.owner === owner, "Cannot set models for a different block. Found: %s, Current: %s", state.owner, owner
        )
        if (!this.models.containsKey(state)) {
            Preconditions.checkArgument(
                disjointToAll(state),
                "Cannot set models for a state for which a partial match has already been configured"
            )
            this.models[state] = BlockStateProvider.ConfiguredModelList(*models)
            for (fullState in owner.getStateDefinition().getPossibleStates()) {
                if (state.test(fullState)) {
                    coveredStates.add(fullState)
                }
            }
        } else {
            this.models.compute(state) { _, cml ->
                cml?.append(
                    *models
                )
            }
        }
        return this
    }

    /**
     * Assign some models to a given [partial state][PartialBlockstate],
     * throwing an exception if the state has already been configured. Otherwise,
     * simply calls [.addModels].
     *
     * @param state The [partial state][PartialBlockstate] for which to set
     * the models
     * @param model A set of models to assign to this state
     * @return this builder
     * @throws IllegalArgumentException if `state` has already been configured
     * @see .addModels
     */
    fun setModels(state: PartialBlockstate, vararg model: ConfiguredModel): VariantBlockStateBuilder {
        Preconditions.checkArgument(
            !models.containsKey(state), "Cannot set models for a state that has already been configured: %s", state
        )
        addModels(state, *model)
        return this
    }

    private fun disjointToAll(newState: PartialBlockstate?): Boolean {
        return coveredStates.stream().noneMatch(newState)
    }

    fun partialState(): PartialBlockstate {
        return PartialBlockstate(owner, this)
    }

    fun forAllStates(mapper: Function<BlockState, Array<ConfiguredModel>>): VariantBlockStateBuilder {
        return forAllStatesExcept(mapper)
    }

    fun forAllStatesExcept(
        mapper: Function<BlockState, Array<ConfiguredModel>>, vararg ignored: Property<*>
    ): VariantBlockStateBuilder {
        val seen: MutableSet<PartialBlockstate> = hashSetOf()
        for (fullState in owner.getStateDefinition().getPossibleStates()) {
            val propertyValues: MutableMap<Property<*>, Comparable<*>> = Maps.newLinkedHashMap(fullState.values)
            for (p in ignored) {
                propertyValues.remove(p)
            }
            val partialState = PartialBlockstate(owner, propertyValues, this)
            if (seen.add(partialState)) {
                setModels(partialState, *mapper.apply(fullState))
            }
        }
        return this
    }

    class PartialBlockstate internal constructor(
        val owner: Block,
        setStates: MutableMap<Property<*>, Comparable<*>>,
        private val outerBuilder: VariantBlockStateBuilder
    ) : Predicate<BlockState> {
        val setStates: SortedMap<Property<*>, Comparable<*>>

        internal constructor(owner: Block, outerBuilder: VariantBlockStateBuilder) : this(
            owner, ImmutableMap.of<Property<*>, Comparable<*>>(), outerBuilder
        )

        init {
            for (entry in setStates.entries) {
                val prop: Property<*> = entry.key
                val value = entry.value
                Preconditions.checkArgument(
                    owner.getStateDefinition().properties.contains(prop),
                    "Property %s not found on block %s",
                    entry,
                    this.owner
                )
                Preconditions.checkArgument(
                    prop.getPossibleValues().contains(value), "%s is not a valid value for %s", value, prop
                )
            }
            this.setStates = Maps.newTreeMap<Property<*>, Property<*>, Comparable<*>>(
                Comparator.comparing(Function { obj: Property<*>? -> obj!!.name })
            )
            this.setStates.putAll(setStates)
        }

        fun <T : Comparable<T>> with(prop: Property<T>, value: T): PartialBlockstate {
            Preconditions.checkArgument(!setStates.containsKey(prop), "Property %s has already been set", prop)
            val newState: MutableMap<Property<*>, Comparable<*>> = HashMap(setStates)

            newState[prop] = value

            return PartialBlockstate(owner, newState, outerBuilder)
        }

        private fun checkValidOwner() {
            Preconditions.checkNotNull<VariantBlockStateBuilder>(
                outerBuilder, "Partial blockstate must have a valid owner to perform this action"
            )
        }

        /**
         * Creates a builder for models to assign to this state, which when completed
         * via [ConfiguredModel.Builder.addModel] will assign the resultant set
         * of models to this state.
         *
         * @return the model builder
         * @see ConfiguredModel.Builder
         */
        fun modelForState(): ConfiguredModel.Builder<VariantBlockStateBuilder> {
            checkValidOwner()
            return ConfiguredModel.builder(outerBuilder, this)
        }

        /**
         * Add models to the current state's variant. For use when it is more convenient
         * to add multiple sets of models, as a replacement for
         * [.setModels].
         *
         * @param models The models to add.
         * @return `this`
         * @throws NullPointerException If the parent builder is `null`
         */
        fun addModels(vararg models: ConfiguredModel): PartialBlockstate {
            checkValidOwner()
            outerBuilder.addModels(this, *models)
            return this
        }

        /**
         * Set this variant's models, and return the parent builder.
         *
         * @param models The models to set
         * @return The parent builder instance
         * @throws NullPointerException If the parent builder is `null`
         */
        fun setModels(vararg models: ConfiguredModel): VariantBlockStateBuilder {
            checkValidOwner()
            return outerBuilder.setModels(this, *models)
        }

        /**
         * Complete this state without adding any new models, and return a new partial
         * state via the parent builder. For use after calling
         * [.addModels].
         *
         * @return A fresh partial state as specified by
         * [VariantBlockStateBuilder.partialState].
         * @throws NullPointerException If the parent builder is `null`
         */
        fun partialState(): PartialBlockstate {
            checkValidOwner()
            return outerBuilder.partialState()
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || javaClass != other.javaClass) return false

            val that = other as PartialBlockstate

            return owner == that.owner && setStates == that.setStates
        }

        override fun hashCode(): Int {
            return Objects.hash(owner, setStates)
        }

        override fun test(t: BlockState): Boolean {
            if (t.block !== this.owner) {
                return false
            }

            for (entry in setStates.entries) {
                if (t.getValue(entry.key) !== entry.value) {
                    return false
                }
            }

            return true
        }

        @Suppress("UNCHECKED_CAST")
        override fun toString(): String {
            val ret = StringBuilder()
            for ((key, value) in setStates) {
                if (ret.isNotEmpty()) ret.append(',')
                ret.append(key!!.name).append('=').append((key as Property<Comparable<Any>>).getName(value as Comparable<Any>))
            }
            return ret.toString()
        }

        companion object {
            @Suppress("UNCHECKED_CAST")
            fun comparingByProperties(): Comparator<PartialBlockstate> {
                // Sort variants inversely by property values, to approximate vanilla style
                return Comparator { s1, s2 ->
                    val propUniverse: SortedSet<Property<*>> = TreeSet(s1.setStates.comparator().reversed())
                    propUniverse.addAll(s1.setStates.keys)
                    propUniverse.addAll(s2!!.setStates.keys)
                    for (prop in propUniverse) {
                        val val1 = s1.setStates[prop] as? Comparable<Any>
                        val val2 = s2.setStates[prop] as? Comparable<Any>
                        if (val1 == null && val2 != null) {
                            return@Comparator -1
                        } else if (val2 == null && val1 != null) {
                            return@Comparator 1
                        } else if (val1 != null && val2 != null) {
                            val cmp = val1.compareTo(val2)
                            if (cmp != 0) {
                                return@Comparator cmp
                            }
                        }
                    }
                    0
                }
            }
        }
    }
}
