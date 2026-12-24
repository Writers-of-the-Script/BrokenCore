/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import com.google.common.collect.ImmutableList
import com.google.common.collect.ObjectArrays
import com.google.gson.JsonObject
import net.minecraft.client.resources.model.BlockModelRotation
import java.util.function.Function
import java.util.stream.IntStream

/**
 * Represents a model with blockstate configurations, e.g. rotation, uvlock, and
 * random weight.
 *
 *
 * Can be manually constructed, created by static factory such as
 * [.allYRotations], or created by builder via
 * [.builder].
 */
@Suppress("unused")
class ConfiguredModel @JvmOverloads constructor(
    model: ModelFile, rotationX: Int = 0, rotationY: Int = 0, uvLock: Boolean = false, weight: Int = DEFAULT_WEIGHT
) {
    val model: ModelFile
    val rotationX: Int
    val rotationY: Int
    val uvLock: Boolean
    val weight: Int

    /**
     * Construct a new [ConfiguredModel].
     *
     * @param model     the underlying model
     * @param rotationX x-rotation to apply to the model
     * @param rotationY y-rotation to apply to the model
     * @param uvLock    if uvlock should be enabled
     * @param weight    the random weight of the model
     *
     * @throws NullPointerException     if `model` is `null`
     * @throws IllegalArgumentException if x and/or y rotation are not valid (see
     * [BlockModelRotation])
     * @throws IllegalArgumentException if weight is less than or equal to zero
     */
    /**
     * Construct a new [ConfiguredModel] with the [ default random weight][.DEFAULT_WEIGHT].
     *
     * @param model     the underlying model
     * @param rotationX x-rotation to apply to the model
     * @param rotationY y-rotation to apply to the model
     * @param uvLock    if uvlock should be enabled
     *
     * @throws NullPointerException     if `model` is `null`
     * @throws IllegalArgumentException if x and/or y rotation are not valid (see
     * [BlockModelRotation])
     */
    /**
     * Construct a new [ConfiguredModel] with the default rotation (0, 0),
     * uvlock (false), and [default random weight][.DEFAULT_WEIGHT].
     *
     * @throws NullPointerException if `model` is `null`
     */
    init {
        this.model = model
        checkRotation(rotationX, rotationY)
        this.rotationX = rotationX
        this.rotationY = rotationY
        this.uvLock = uvLock
        checkWeight(weight)
        this.weight = weight
    }

    fun toJSON(includeWeight: Boolean): JsonObject {
        val modelJson = JsonObject()
        modelJson.addProperty("model", model.location.toString())
        if (rotationX != 0) modelJson.addProperty("x", rotationX)
        if (rotationY != 0) modelJson.addProperty("y", rotationY)
        if (uvLock) modelJson.addProperty("uvlock", uvLock)
        if (includeWeight && weight != DEFAULT_WEIGHT) modelJson.addProperty("weight", weight)
        return modelJson
    }

    /**
     * A builder for [ConfiguredModel]s, which can contain a callback for
     * processing the finished result. If no callback is available (e.g. in the case
     * of [ConfiguredModel.builder]), some methods will not be available.
     *
     *
     * Multiple models can be configured at once through the use of
     * [.nextModel].
     *
     * @param <T> the type of the owning builder, which supplied the callback, and
     * will be returned upon completion.
    </T> */
    class Builder<T> @JvmOverloads internal constructor(
        private val callback: Function<Array<ConfiguredModel>, T>? = null,
        private val otherModels: MutableList<ConfiguredModel> = ImmutableList.of()
    ) {
        private var model: ModelFile? = null
        private var rotationX = 0
        private var rotationY = 0
        private var uvLock = false
        private var weight: Int = DEFAULT_WEIGHT

        /**
         * Set the underlying model object for this configured model.
         *
         * @param model the model
         * @return this builder
         * @throws NullPointerException if `model` is `null`
         */
        fun modelFile(model: ModelFile): Builder<T> {
            Preconditions.checkNotNull<ModelFile>(model, "Model must not be null")
            this.model = model
            return this
        }

        /**
         * Set the x-rotation for this model.
         *
         * @param value the x-rotation value
         * @return this builder
         * @throws IllegalArgumentException if `value` is not a valid x-rotation
         * (see [BlockModelRotation])
         */
        fun rotationX(value: Int): Builder<T> {
            checkRotation(value, rotationY)
            rotationX = value
            return this
        }

        /**
         * Set the y-rotation for this model.
         *
         * @param value the y-rotation value
         * @return this builder
         * @throws IllegalArgumentException if `value` is not a valid y-rotation
         * (see [BlockModelRotation])
         */
        fun rotationY(value: Int): Builder<T> {
            checkRotation(rotationX, value)
            rotationY = value
            return this
        }

        fun uvLock(value: Boolean): Builder<T> {
            uvLock = value
            return this
        }

        /**
         * Set the random weight for this model.
         *
         * @param value the weight value
         * @return this builder
         * @throws IllegalArgumentException if `value` is less than or equal to
         * zero
         */
        fun weight(value: Int): Builder<T> {
            checkWeight(value)
            weight = value
            return this
        }

        /**
         * Build the most recent model, as if [.nextModel] was never called.
         * Useful for single-model builders.
         *
         * @return the most recently configured model
         */
        fun buildLast(): ConfiguredModel {
            return ConfiguredModel(model!!, rotationX, rotationY, uvLock, weight)
        }

        /**
         * Build all configured models and return them as an array.
         *
         * @return the array of built models.
         */
        fun build(): Array<ConfiguredModel> {
            return ObjectArrays.concat<ConfiguredModel>(otherModels.toTypedArray<ConfiguredModel>(), buildLast())
        }

        /**
         * Apply the contained callback and return the owning builder object. What the
         * callback does is not defined by this class, but most likely it adds the built
         * models to the current variant being configured.
         *
         *
         * Known callbacks include:
         *
         *  * [VariantBlockStateBuilder.PartialBlockstate.modelForState]
         *  * [MultiPartBlockStateBuilder.part]
         *
         *
         * @return the owning builder object
         * @throws NullPointerException if there is no owning builder (and thus no callback)
         */
        fun addModel(): T {
            Preconditions.checkNotNull<Function<Array<ConfiguredModel>, T>>(
                callback, "Cannot use addModel() without an owning builder present"
            )
            return callback!!.apply(build())
        }

        /**
         * Complete the current model and return a new builder instance with the same
         * callback, and storing all previously built models.
         *
         * @return a new builder for configuring the next model
         */
        fun nextModel(): Builder<T> {
            return Builder(callback, mutableListOf(*build()))
        }
    }

    companion object {
        /**
         * The default random weight of configured models, used by convenience
         * overloads.
         */
        const val DEFAULT_WEIGHT: Int = 1

        private fun validRotations(): IntStream {
            return IntStream.range(0, 4).map { it * 90 }
        }

        @JvmOverloads
        fun allYRotations(
            model: ModelFile, x: Int, uvLock: Boolean, weight: Int = DEFAULT_WEIGHT
        ): Array<ConfiguredModel> {
            return validRotations().mapToObj { y ->
                ConfiguredModel(
                    model, x, y, uvLock, weight
                )
            }.toList().toTypedArray()
        }

        @JvmOverloads
        fun allRotations(model: ModelFile, uvLock: Boolean, weight: Int = DEFAULT_WEIGHT): Array<ConfiguredModel> {
            return validRotations().mapToObj { x ->
                allYRotations(
                    model, x, uvLock, weight
                )
            }.toList().flatMap(Array<ConfiguredModel>::toList).toTypedArray()
        }

        fun checkRotation(rotationX: Int, rotationY: Int) {
            Preconditions.checkArgument(
                BlockModelRotation.by(rotationX, rotationY) != null,
                "Invalid model rotation x=%d, y=%d",
                rotationX,
                rotationY
            )
        }

        fun checkWeight(weight: Int) {
            Preconditions.checkArgument(
                weight >= 1, "Model weight must be greater than or equal to 1. Found: %d", weight
            )
        }

        /**
         * Create a new unowned [Builder].
         *
         * @return the builder
         * @see Builder
         */
        fun builder(): Builder<*> {
            return Builder<Any>()
        }

        @JvmStatic
        fun builder(
            outer: VariantBlockStateBuilder, state: VariantBlockStateBuilder.PartialBlockstate
        ): Builder<VariantBlockStateBuilder> {
            return Builder({ models ->
                outer.setModels(
                    state, *models
                )
            }, ImmutableList.of())
        }

        @JvmStatic
        fun builder(outer: MultiPartBlockStateBuilder): Builder<MultiPartBlockStateBuilder.PartBuilder> {
            return Builder(
                { models ->
                    val ret = outer.PartBuilder(
                        BlockStateProvider.ConfiguredModelList(
                            *models
                        )
                    )
                    outer.addPart(ret)
                    ret
                }, ImmutableList.of()
            )
        }
    }
}
