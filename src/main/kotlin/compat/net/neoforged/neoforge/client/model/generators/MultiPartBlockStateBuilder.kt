/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import com.google.common.collect.Multimap
import com.google.common.collect.MultimapBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import compat.net.neoforged.neoforge.client.model.generators.ConfiguredModel.Companion.builder
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.Property

class MultiPartBlockStateBuilder(private val owner: Block) : IGeneratedBlockState {
    private val parts: MutableList<PartBuilder> = ArrayList<PartBuilder>()

    /**
     * Creates a builder for models to assign to a [PartBuilder], which when
     * completed via [ConfiguredModel.Builder.addModel] will assign the
     * resultant set of models to the part and return it for further processing.
     *
     * @return the model builder
     * @see ConfiguredModel.Builder
     */
    fun part(): ConfiguredModel.Builder<PartBuilder> {
        return builder(this)
    }

    fun addPart(part: PartBuilder?): MultiPartBlockStateBuilder {
        this.parts.add(part!!)
        return this
    }

    override fun toJson(): JsonObject {
        val variants = JsonArray()
        for (part in parts) {
            variants.add(part.toJson())
        }
        val main = JsonObject()
        main.add("multipart", variants)
        return main
    }

    @Suppress("unused")
    inner class PartBuilder internal constructor(var models: BlockStateProvider.ConfiguredModelList) {
        var useOr: Boolean = false
        val conditions: Multimap<Property<*>, Comparable<*>> =
            MultimapBuilder.linkedHashKeys().arrayListValues().build()
        val nestedConditionGroups: MutableList<ConditionGroup> = ArrayList<ConditionGroup>()

        /**
         * Makes this part get applied if any of the conditions/condition groups are true, instead of all of them needing to be true.
         */
        fun useOr(): PartBuilder {
            this.useOr = true
            return this
        }

        /**
         * Set a condition for this part, which consists of a property and a set of
         * valid values. Can be called multiple times for multiple different properties.
         *
         * @param <T>    the type of the property value
         * @param prop   the property
         * @param values a set of valid values
         * @return this builder
         * @throws NullPointerException     if `prop` is `null`
         * @throws NullPointerException     if `values` is `null`
         * @throws IllegalArgumentException if `values` is empty
         * @throws IllegalArgumentException if `prop` has already been configured
         * @throws IllegalArgumentException if `prop` is not applicable to the
         * current block's state
         * @throws IllegalStateException    if `!nestedConditionGroups.isEmpty()`
        </T> */
        @SafeVarargs
        fun <T : Comparable<T>> condition(prop: Property<T>, vararg values: T): PartBuilder {
            Preconditions.checkArgument(values.isNotEmpty(), "Value list must not be empty")
            Preconditions.checkArgument(
                !conditions.containsKey(prop), "Cannot set condition for property \"%s\" more than once", prop.name
            )
            Preconditions.checkArgument(canApplyTo(owner), "IProperty %s is not valid for the block %s", prop, owner)
            Preconditions.checkState(
                nestedConditionGroups.isEmpty(),
                "Can't have normal conditions if there are already nested condition groups"
            )
            this.conditions.putAll(prop, listOf(*values))
            return this
        }

        /**
         * Allows having nested groups of conditions if there are not any normal conditions.
         *
         * @throws IllegalStateException if `!conditions.isEmpty()`
         */
        fun nestedGroup(): ConditionGroup {
            Preconditions.checkState(
                conditions.isEmpty, "Can't have nested condition groups if there are already normal conditions"
            )
            val group = ConditionGroup()
            this.nestedConditionGroups.add(group)
            return group
        }

        fun end(): MultiPartBlockStateBuilder {
            return this@MultiPartBlockStateBuilder
        }

        fun toJson(): JsonObject {
            val out = JsonObject()
            if (!conditions.isEmpty) {
                out.add("when", toJson(this.conditions, this.useOr))
            } else if (!nestedConditionGroups.isEmpty()) {
                out.add("when", toJson(this.nestedConditionGroups, this.useOr))
            }
            out.add("apply", models.toJSON())
            return out
        }

        fun canApplyTo(b: Block): Boolean {
            return b.getStateDefinition().properties.containsAll(conditions.keySet())
        }

        inner class ConditionGroup {
            val conditions: Multimap<Property<*>, Comparable<*>> =
                MultimapBuilder.linkedHashKeys().arrayListValues().build()
            val nestedConditionGroups: MutableList<ConditionGroup> = ArrayList<ConditionGroup>()
            private var parent: ConditionGroup? = null
            var useOr: Boolean = false

            /**
             * Set a condition for this part, which consists of a property and a set of
             * valid values. Can be called multiple times for multiple different properties.
             *
             * @param <T>    the type of the property value
             * @param prop   the property
             * @param values a set of valid values
             * @return this builder
             * @throws NullPointerException     if `prop` is `null`
             * @throws NullPointerException     if `values` is `null`
             * @throws IllegalArgumentException if `values` is empty
             * @throws IllegalArgumentException if `prop` has already been configured
             * @throws IllegalArgumentException if `prop` is not applicable to the
             * current block's state
             * @throws IllegalStateException    if `!nestedConditionGroups.isEmpty()`
            </T> */
            @SafeVarargs
            fun <T : Comparable<T>> condition(prop: Property<T>, vararg values: T): ConditionGroup {
                Preconditions.checkArgument(values.isNotEmpty(), "Value list must not be empty")
                Preconditions.checkArgument(
                    !conditions.containsKey(prop), "Cannot set condition for property \"%s\" more than once", prop.name
                )
                Preconditions.checkArgument(
                    canApplyTo(owner), "IProperty %s is not valid for the block %s", prop, owner
                )
                Preconditions.checkState(
                    nestedConditionGroups.isEmpty(),
                    "Can't have normal conditions if there are already nested condition groups"
                )
                this.conditions.putAll(prop, listOf(*values))
                return this
            }

            /**
             * Allows having nested groups of conditions if there are not any normal conditions.
             *
             * @throws IllegalStateException if `!conditions.isEmpty()`
             */
            fun nestedGroup(): ConditionGroup {
                Preconditions.checkState(
                    conditions.isEmpty, "Can't have nested condition groups if there are already normal conditions"
                )
                val group: ConditionGroup = ConditionGroup()
                group.parent = this
                this.nestedConditionGroups.add(group)
                return group
            }

            /**
             * Ends this nested condition group and returns the parent condition group
             *
             * @throws IllegalStateException If this is not a nested condition group
             */
            fun endNestedGroup(): ConditionGroup {
                checkNotNull(parent) { "This condition group is not nested, use end() instead" }
                return parent!!
            }

            /**
             * Ends this condition group and returns the part builder
             *
             * @throws IllegalStateException If this is a nested condition group
             */
            fun end(): PartBuilder {
                check(this.parent == null) { "This is a nested condition group, use endNestedGroup() instead" }
                return this@PartBuilder
            }

            /**
             * Makes this part get applied if any of the conditions/condition groups are true, instead of all of them needing to be true.
             */
            fun useOr(): ConditionGroup {
                this.useOr = true
                return this
            }

            fun toJson(): JsonObject {
                if (!this.conditions.isEmpty) {
                    return toJson(this.conditions, this.useOr)
                } else if (!this.nestedConditionGroups.isEmpty()) {
                    return toJson(this.nestedConditionGroups, this.useOr)
                }
                return JsonObject()
            }
        }
    }

    companion object {
        private fun toJson(conditions: MutableList<PartBuilder.ConditionGroup>, useOr: Boolean): JsonObject {
            val groupJson = JsonObject()
            val innerGroupJson = JsonArray()
            groupJson.add(if (useOr) "OR" else "AND", innerGroupJson)
            for (group in conditions) {
                innerGroupJson.add(group.toJson())
            }
            return groupJson
        }

        private fun toJson(conditions: Multimap<Property<*>, Comparable<*>>, useOr: Boolean): JsonObject {
            var groupJson = JsonObject()
            for (e in conditions.asMap().entries) {
                val activeString = StringBuilder()
                for (el in e.value) {
                    if (activeString.isNotEmpty()) activeString.append("|")
                    @Suppress("UNCHECKED_CAST")
                    activeString.append(
                        (e.key as Property<Comparable<Any>>)
                            .getName(el as Comparable<Any>)
                    )
                }
                groupJson.addProperty(e.key.name, activeString.toString())
            }
            if (useOr) {
                val innerWhen = JsonArray()
                for (entry in groupJson.entrySet()) {
                    val obj = JsonObject()
                    obj.add(entry.key, entry.value)
                    innerWhen.add(obj)
                }
                groupJson = JsonObject()
                groupJson.add("OR", innerWhen)
            }
            return groupJson
        }
    }
}
