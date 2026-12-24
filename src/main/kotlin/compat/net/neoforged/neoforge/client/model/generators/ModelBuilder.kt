/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.math.Transformation
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import compat.net.neoforged.neoforge.common.util.TransformationHelper
import compat.net.neoforged.neoforge.mixin.BlockElementAccessor
import compat.net.neoforged.neoforge.mixin.GuiLightAccessor
import compat.net.neoforged.neoforge.mixin.ItemTransformDeserializerAccessor
import net.minecraft.client.renderer.block.model.*
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemDisplayContext
import org.jetbrains.annotations.VisibleForTesting
import org.joml.Quaternionf
import org.joml.Vector3f
import java.util.*
import java.util.function.*
import java.util.stream.Collectors

/**
 * General purpose model builder, contains all the commonalities between item
 * and block models.
 *
 * @see ModelProvider
 *
 * @see BlockModelBuilder
 *
 * @see ItemModelBuilder
 *
 *
 * @param <T> Self type, for simpler chaining of methods.
</T> */
@Suppress("unused")
open class ModelBuilder<T : ModelBuilder<T>> protected constructor(
    outputLocation: ResourceLocation, @JvmField protected val existingFileHelper: ExistingFileHelper
) : ModelFile(outputLocation) {
    protected var parent: ModelFile? = null
    protected val textures: MutableMap<String, String> = linkedMapOf()
    protected val transforms: TransformsBuilder = TransformsBuilder()
    protected var renderType: String? = null
    protected var ambientOcclusion: Boolean = true
    protected var guiLight: BlockModel.GuiLight? = null
    protected val elements: MutableList<ElementBuilder> = arrayListOf()
    protected var customLoader: CustomLoaderBuilder<T>? = null
    private val rootTransforms: RootTransformsBuilder = RootTransformsBuilder()

    @Suppress("UNCHECKED_CAST")
    private fun self(): T = this as T
    override fun exists(): Boolean = true

    /**
     * Set the parent model for the current model.
     *
     * @param parent the parent model
     * @return this builder
     * @throws NullPointerException  if `parent` is `null`
     * @throws IllegalStateException if `parent` does not [exist][ModelFile.assertExistence]
     */
    fun parent(parent: ModelFile): T {
        parent.assertExistence()

        this.parent = parent

        return self()
    }

    /**
     * Set the texture for a given dictionary key.
     *
     * @param key     the texture key
     * @param texture the texture, can be another key e.g. `"#all"`
     * @return this builder
     * @throws NullPointerException  if `key` is `null`
     * @throws NullPointerException  if `texture` is `null`
     * @throws IllegalStateException if `texture` is not a key (does not start
     * with `'#'`) and does not exist in any
     * known resource pack
     */
    fun texture(key: String, texture: String): T {
        if (texture[0] == '#') {
            textures[key] = texture
            return self()
        } else {
            val asLoc: ResourceLocation = if (texture.contains(":")) {
                ResourceLocation.parse(texture)
            } else {
                ResourceLocation.fromNamespaceAndPath(location.namespace, texture)
            }

            return texture(key, asLoc)
        }
    }

    /**
     * Set the texture for a given dictionary key.
     *
     * @param key     the texture key
     * @param texture the texture
     * @return this builder
     * @throws NullPointerException  if `key` is `null`
     * @throws NullPointerException  if `texture` is `null`
     * @throws IllegalStateException if `texture` is not a key (does not start
     * with `'#'`) and does not exist in any
     * known resource pack
     */
    fun texture(key: String, texture: ResourceLocation): T {
        Preconditions.checkArgument(
            existingFileHelper.exists(texture, ModelProvider.TEXTURE),
            "Texture %s does not exist in any known resource pack",
            texture
        )

        textures[key] = texture.toString()

        return self()
    }

    /**
     * Set the render type for this model.
     *
     * @param renderType the render type.
     * @return this builder
     * @throws NullPointerException if `renderType` is `null`
     */
    fun renderType(renderType: String): T = renderType(ResourceLocation.parse(renderType))

    /**
     * Set the render type for this model.
     *
     * @param renderType the render type.
     * @return this builder
     * @throws NullPointerException if `renderType` is `null`
     */
    fun renderType(renderType: ResourceLocation): T {
        this.renderType = renderType.toString()
        return self()
    }

    fun transforms(): TransformsBuilder = transforms

    fun ao(ao: Boolean): T {
        ambientOcclusion = ao
        return self()
    }

    fun guiLight(light: BlockModel.GuiLight): T {
        guiLight = light
        return self()
    }

    fun element(): ElementBuilder {
        Preconditions.checkState(
            customLoader == null || customLoader?.allowInlineElements == true,
            "Custom model loader %s does not support inline elements",
            if (customLoader != null) customLoader?.loaderId else null
        )

        val ret = ElementBuilder()

        elements.add(ret)

        return ret
    }

    /**
     * Get an existing element builder
     *
     * @param index the index of the existing element builder
     * @return the element builder
     * @throws IndexOutOfBoundsException if `` index is out of bounds
     */
    fun element(index: Int): ElementBuilder {
        Preconditions.checkState(
            customLoader == null || customLoader?.allowInlineElements == true,
            "Custom model loader %s does not support inline elements",
            if (customLoader != null) customLoader?.loaderId else null
        )

        Preconditions.checkElementIndex(index, elements.size, "Element index")

        return elements[index]
    }

    val elementCount: Int
        /**
         * {@return the number of elements in this model builder}
         */
        get() = elements.size

    /**
     * Use a custom loader instead of the vanilla elements.
     *
     * @param customLoaderFactory function that returns the custom loader to set, given this and the [.existingFileHelper]
     * @return the custom loader builder
     */
    fun <L : CustomLoaderBuilder<T>> customLoader(customLoaderFactory: BiFunction<T, ExistingFileHelper, L>): L {
        val customLoader = customLoaderFactory.apply(self(), existingFileHelper)
        Preconditions.checkState(
            customLoader.allowInlineElements || elements.isEmpty(),
            "Custom model loader %s does not support inline elements",
            customLoader.loaderId
        )

        this.customLoader = customLoader

        return customLoader
    }

    fun rootTransforms(): RootTransformsBuilder = rootTransforms

    @VisibleForTesting
    open fun toJson(): JsonObject {
        val root = JsonObject()

        if (parent != null) root.addProperty("parent", parent!!.location.toString())
        if (!ambientOcclusion) root.addProperty("ambientocclusion", false)

        @Suppress("CAST_NEVER_SUCCEEDS") if (guiLight != null) root.addProperty(
            "gui_light", (guiLight as GuiLightAccessor).`brokencore$getSerializedName`()
        )

        if (renderType != null) root.addProperty("render_type", renderType)

        val transforms = transforms.build()

        if (!transforms.isEmpty()) {
            val display = JsonObject()

            for (e in transforms.entries) {
                val transform = JsonObject()
                val vec = e.value

                if (vec == ItemTransform.NO_TRANSFORM) continue

                if (vec.translation != ItemTransformDeserializerAccessor.`brokencore$getDefaultTranslation`()) {
                    transform.add("translation", serializeVector3f(e.value.translation))
                }

                if (vec.rotation != ItemTransformDeserializerAccessor.`brokencore$getDefaultRotation`()) {
                    transform.add("rotation", serializeVector3f(vec.rotation))
                }

                if (vec.scale != ItemTransformDeserializerAccessor.`brokencore$getDefaultScale`()) {
                    transform.add("scale", serializeVector3f(e.value.scale))
                }

                display.add(e.key.serializedName, transform)
            }

            root.add("display", display)
        }

        if (!textures.isEmpty()) {
            val textures = JsonObject()

            for (e in this.textures.entries) {
                textures.addProperty(e.key, serializeLocOrKey(e.value))
            }

            root.add("textures", textures)
        }

        if (!elements.isEmpty()) {
            val elements = JsonArray()

            this.elements.stream().map(ModelBuilder<T>.ElementBuilder::build).forEach { part ->
                val partObj = JsonObject()

                partObj.add("from", serializeVector3f(part!!.from))
                partObj.add("to", serializeVector3f(part.to))

                if (part.rotation != null) {
                    val rotation = JsonObject()

                    rotation.add("origin", serializeVector3f(part.rotation.origin()))
                    rotation.addProperty("axis", part.rotation.axis().serializedName)
                    rotation.addProperty("angle", part.rotation.angle())

                    if (part.rotation.rescale()) rotation.addProperty("rescale", part.rotation.rescale())

                    partObj.add("rotation", rotation)
                }

                if (!part.shade) partObj.addProperty("shade", false)

                val faces = JsonObject()

                for (dir in Direction.entries) {
                    val face = part.faces[dir] ?: continue
                    val faceObj = JsonObject()

                    faceObj.addProperty("texture", serializeLocOrKey(face.texture()))

                    if (!face.uv().uvs.contentEquals((part as BlockElementAccessor).`brokencore$uvsByFace`(dir))) faceObj.add(
                        "uv", Gson().toJsonTree(face.uv().uvs)
                    )

                    if (face.cullForDirection() != null) faceObj.addProperty(
                        "cullface", face.cullForDirection()!!.serializedName
                    )

                    if (face.uv().rotation != 0) faceObj.addProperty("rotation", face.uv().rotation)
                    if (face.tintIndex() != -1) faceObj.addProperty("tintindex", face.tintIndex())

                    faces.add(dir.serializedName, faceObj)
                }

                if (!part.faces.isEmpty()) partObj.add("faces", faces)

                elements.add(partObj)
            }

            root.add("elements", elements)
        }

        // If there were any transform properties set, add them to the output.
        val transform = rootTransforms.toJson()

        if (transform.size() > 0) {
            root.add("transform", transform)
        }

        if (customLoader != null) return customLoader!!.toJson(root)

        return root
    }

    private fun serializeLocOrKey(tex: String): String =
        if (tex[0] == '#') tex else ResourceLocation.parse(tex).toString()

    private fun serializeVector3f(vec: Vector3f): JsonArray {
        val ret = JsonArray()

        ret.add(serializeFloat(vec.x()))
        ret.add(serializeFloat(vec.y()))
        ret.add(serializeFloat(vec.z()))

        return ret
    }

    private fun serializeFloat(f: Float): Number = if (f.toInt().toFloat() == f) {
        f.toInt()
    } else f

    inner class ElementBuilder {
        private var from = Vector3f()
        private var to = Vector3f(16f, 16f, 16f)
        private val faces: MutableMap<Direction, FaceBuilder> = linkedMapOf()
        private var rotation: RotationBuilder? = null
        private var shade = true

        private fun validateCoordinate(coord: Float, name: Char) {
            Preconditions.checkArgument(
                !(coord < -16.0f) && !(coord > 32.0f),
                "Position $name out of range, must be within [-16, 32]. Found: %d",
                coord
            )
        }

        private fun validatePosition(pos: Vector3f) {
            validateCoordinate(pos.x(), 'x')
            validateCoordinate(pos.y(), 'y')
            validateCoordinate(pos.z(), 'z')
        }

        /**
         * Set the "from" position for this element.
         *
         * @param x x-position for this vector
         * @param y y-position for this vector
         * @param z z-position for this vector
         * @return this builder
         * @throws IllegalArgumentException if the vector is out of bounds (any
         * coordinate not between -16 and 32,
         * inclusive)
         */
        fun from(x: Float, y: Float, z: Float): ElementBuilder {
            from = Vector3f(x, y, z)
            validatePosition(from)
            return this
        }

        /**
         * Set the "to" position for this element.
         *
         * @param x x-position for this vector
         * @param y y-position for this vector
         * @param z z-position for this vector
         * @return this builder
         * @throws IllegalArgumentException if the vector is out of bounds (any
         * coordinate not between -16 and 32,
         * inclusive)
         */
        fun to(x: Float, y: Float, z: Float): ElementBuilder {
            to = Vector3f(x, y, z)
            validatePosition(to)
            return this
        }

        /**
         * Return or create the face builder for the given direction.
         *
         * @param dir the direction
         * @return the face builder for the given direction
         * @throws NullPointerException if `dir` is `null`
         */
        fun face(dir: Direction) = faces.computeIfAbsent(dir, ::FaceBuilder)

        fun rotation(): RotationBuilder {
            if (rotation == null) {
                rotation = RotationBuilder()
            }

            return rotation!!
        }

        fun shade(shade: Boolean) = apply { this.shade = shade }

        /**
         * Modify all *possible* faces dynamically using a function, creating new
         * faces as necessary.
         *
         * @param action the function to apply to each direction
         * @return this builder
         * @throws NullPointerException if `action` is `null`
         */
        fun allFaces(action: BiConsumer<Direction, FaceBuilder>) = apply {
            Arrays.stream(Direction.entries.toTypedArray()).forEach { action.accept(it, face(it)) }
        }

        /**
         * Creates *possible* faces for the model as needed, excluding those
         * specified in the second argument, and then applies a function to modify added faces.
         *
         * @param action the function to apply to each direction
         * @param exc    directions which will be excluded from adding to model file
         * @return this builder
         * @throws NullPointerException if `action` is `null`
         */
        fun allFacesExcept(action: BiConsumer<Direction, FaceBuilder>, exc: MutableSet<Direction>) = apply {
            Arrays.stream(Direction.entries.toTypedArray()).filter { !exc.contains(it) }
                .forEach { action.accept(it, face(it)) }
        }

        /**
         * Modify all *existing* faces dynamically using a function.
         *
         * @param action the function to apply to each direction
         * @return this builder
         * @throws NullPointerException if `action` is `null`
         */
        fun faces(action: BiConsumer<Direction, FaceBuilder>) =
            apply { faces.entries.stream().forEach { action.accept(it.key, it.value) } }

        /**
         * Texture all *possible* faces in the current element with the given
         * texture, creating new faces where necessary.
         *
         * @param texture the texture
         * @return this builder
         * @throws NullPointerException if `texture` is `null`
         */
        fun textureAll(texture: String) = allFaces(addTexture(texture))

        /**
         * Texture all *existing* faces in the current element with the given
         * texture.
         *
         * @param texture the texture
         * @return this builder
         * @throws NullPointerException if `texture` is `null`
         */
        fun texture(texture: String) = faces(addTexture(texture))

        /**
         * Create a typical cube element, creating new faces as needed, applying the
         * given texture, and setting the cullface.
         *
         * @param texture the texture
         * @return this builder
         * @throws NullPointerException if `texture` is `null`
         */
        fun cube(texture: String) = allFaces(addTexture(texture).andThen { dir, f -> f.cullFace(dir) })

        private fun addTexture(texture: String): BiConsumer<Direction, FaceBuilder> {
            return BiConsumer { _, f -> f.texture(texture) }
        }

        fun build(): BlockElement {
            val faces: MutableMap<Direction, BlockElementFace> = faces.entries.stream().collect(
                Collectors.toMap(
                    { it.key },
                    { it.value.build() },
                    { _, _ -> throw IllegalArgumentException() },
                    { linkedMapOf() })
            )

            return BlockElement(from, to, faces, rotation?.build(), shade)
        }

        fun end(): T = self()

        inner class FaceBuilder internal constructor(dir: Direction) {
            private var cullface: Direction? = null
            private var tintindex = -1
            private var texture = MissingTextureAtlasSprite.getLocation().toString()
            private var uvs: FloatArray? = null
            private var rotation = FaceRotation.ZERO

            fun cullFace(dir: Direction) = apply { cullface = dir }
            fun tintIndex(index: Int) = apply { tintindex = index }

            /**
             * Set the texture for the current face.
             *
             * @param texture the texture
             * @return this builder
             * @throws NullPointerException if `texture` is `null`
             */
            fun texture(texture: String): FaceBuilder {
                Preconditions.checkNotNull<String?>(texture, "Texture must not be null")
                this.texture = texture
                return this
            }

            fun uvs(u1: Float, v1: Float, u2: Float, v2: Float): FaceBuilder {
                uvs = floatArrayOf(u1, v1, u2, v2)
                return this
            }

            /**
             * Set the texture rotation for the current face.
             *
             * @param rot the rotation
             * @return this builder
             * @throws NullPointerException if `rot` is `null`
             */
            fun rotation(rot: FaceRotation) = apply { rotation = rot }

            fun build(): BlockElementFace {
                checkNotNull(texture) { "A model face must have a texture" }

                return BlockElementFace(cullface, tintindex, texture, BlockFaceUV(uvs, rotation.rotation))
            }

            fun end() = this@ElementBuilder
        }

        inner class RotationBuilder {
            private var origin: Vector3f? = null
            private var axis: Direction.Axis? = null
            private var angle = 0f
            private var rescale = false

            fun origin(x: Float, y: Float, z: Float) = apply { origin = Vector3f(x, y, z) }

            /**
             * @param axis the axis of rotation
             * @return this builder
             * @throws NullPointerException if `axis` is `null`
             */
            fun axis(axis: Direction.Axis) = apply { this.axis = axis }

            /**
             * @param angle the rotation angle
             * @return this builder
             * @throws IllegalArgumentException if `angle` is invalid (not one of 0, +/-22.5, +/-45)
             */
            fun angle(angle: Float): RotationBuilder {
                // Same logic from BlockPart.Deserializer#parseAngle
                Preconditions.checkArgument(
                    angle == 0.0f || Mth.abs(angle) == 22.5f || Mth.abs(angle) == 45.0f,
                    "Invalid rotation %f found, only -45/-22.5/0/22.5/45 allowed",
                    angle
                )

                this.angle = angle

                return this
            }

            fun rescale(rescale: Boolean) = apply { this.rescale = rescale }
            fun build(): BlockElementRotation = BlockElementRotation(origin!!, axis!!, angle, rescale)
            fun end() = this@ElementBuilder
        }
    }

    enum class FaceRotation(val rotation: Int) {
        ZERO(0), CLOCKWISE_90(90), UPSIDE_DOWN(180), COUNTERCLOCKWISE_90(270),
    }

    inner class TransformsBuilder {
        private val transforms: MutableMap<ItemDisplayContext, TransformVecBuilder> = linkedMapOf()

        /**
         * Begin building a new transform for the given perspective.
         *
         * @param type the perspective to create or return the builder for
         * @return the builder for the given perspective
         * @throws NullPointerException if `type` is `null`
         */
        fun transform(type: ItemDisplayContext): TransformVecBuilder =
            transforms.computeIfAbsent(type, ::TransformVecBuilder)

        fun build(): MutableMap<ItemDisplayContext, ItemTransform> = transforms.entries.stream().collect(
            Collectors.toMap(
                { it.key },
                { it.value.build() },
                { k1, k2 -> throw IllegalArgumentException() },
                { linkedMapOf() })
        )

        fun end(): T = self()

        inner class TransformVecBuilder internal constructor(type: ItemDisplayContext) {
            private var rotation = Vector3f(ItemTransformDeserializerAccessor.`brokencore$getDefaultRotation`())
            private var translation = Vector3f(ItemTransformDeserializerAccessor.`brokencore$getDefaultTranslation`())
            private var scale = Vector3f(ItemTransformDeserializerAccessor.`brokencore$getDefaultScale`())

            fun rotation(x: Float, y: Float, z: Float) = apply { rotation = Vector3f(x, y, z) }
            fun leftRotation(x: Float, y: Float, z: Float) = rotation(x, y, z)
            fun translation(x: Float, y: Float, z: Float) = apply { translation = Vector3f(x, y, z) }
            fun scale(sc: Float) = scale(sc, sc, sc)
            fun scale(x: Float, y: Float, z: Float) = apply { scale = Vector3f(x, y, z) }
            fun build() = ItemTransform(rotation, translation, scale)
            fun end() = this@TransformsBuilder
        }
    }

    inner class RootTransformsBuilder internal constructor() {
        private var translation = Vector3f()
        private var leftRotation = Quaternionf()
        private var rightRotation = Quaternionf()
        private var scale: Vector3f = ONE
        private var origin: TransformationHelper.TransformOrigin? = null
        private var originVec: Vector3f? = null

        /**
         * Sets the translation of the root transform.
         *
         * @param translation the translation
         * @return this builder
         * @throws NullPointerException if `translation` is `null`
         */
        fun translation(translation: Vector3f) = apply { this.translation = translation }

        /**
         * Sets the translation of the root transform.
         *
         * @param x x translation
         * @param y y translation
         * @param z z translation
         * @return this builder
         */
        fun translation(x: Float, y: Float, z: Float) = translation(Vector3f(x, y, z))

        /**
         * Sets the left rotation of the root transform.
         *
         * @param rotation the left rotation
         * @return this builder
         * @throws NullPointerException if `rotation` is `null`
         */
        fun rotation(rotation: Quaternionf) = apply { leftRotation = rotation }

        /**
         * Sets the left rotation of the root transform.
         *
         * @param x         x rotation
         * @param y         y rotation
         * @param z         z rotation
         * @param isDegrees whether the rotation is in degrees or radians
         * @return this builder
         */
        fun rotation(x: Float, y: Float, z: Float, isDegrees: Boolean) =
            rotation(TransformationHelper.quatFromXYZ(x, y, z, isDegrees))

        /**
         * Sets the left rotation of the root transform.
         *
         * @param leftRotation the left rotation
         * @return this builder
         * @throws NullPointerException if `leftRotation` is `null`
         */
        fun leftRotation(leftRotation: Quaternionf) = rotation(leftRotation)

        /**
         * Sets the left rotation of the root transform.
         *
         * @param x         x rotation
         * @param y         y rotation
         * @param z         z rotation
         * @param isDegrees whether the rotation is in degrees or radians
         * @return this builder
         */
        fun leftRotation(x: Float, y: Float, z: Float, isDegrees: Boolean) =
            leftRotation(TransformationHelper.quatFromXYZ(x, y, z, isDegrees))

        /**
         * Sets the right rotation of the root transform.
         *
         * @param rightRotation the right rotation
         * @return this builder
         * @throws NullPointerException if `rightRotation` is `null`
         */
        fun rightRotation(rightRotation: Quaternionf) = apply { this.rightRotation = rightRotation }

        /**
         * Sets the right rotation of the root transform.
         *
         * @param x         x rotation
         * @param y         y rotation
         * @param z         z rotation
         * @param isDegrees whether the rotation is in degrees or radians
         * @return this builder
         */
        fun rightRotation(x: Float, y: Float, z: Float, isDegrees: Boolean) =
            apply { rightRotation(TransformationHelper.quatFromXYZ(x, y, z, isDegrees)) }

        /**
         * Sets the right rotation of the root transform.
         *
         * @param postRotation the right rotation
         * @return this builder
         * @throws NullPointerException if `rightRotation` is `null`
         */
        fun postRotation(postRotation: Quaternionf) = rightRotation(postRotation)

        /**
         * Sets the right rotation of the root transform.
         *
         * @param x         x rotation
         * @param y         y rotation
         * @param z         z rotation
         * @param isDegrees whether the rotation is in degrees or radians
         * @return this builder
         */
        fun postRotation(x: Float, y: Float, z: Float, isDegrees: Boolean) =
            postRotation(TransformationHelper.quatFromXYZ(x, y, z, isDegrees))

        /**
         * Sets the scale of the root transform.
         *
         * @param scale the scale
         * @return this builder
         */
        fun scale(scale: Float) = scale(Vector3f(scale, scale, scale))

        /**
         * Sets the scale of the root transform.
         *
         * @param xScale x scale
         * @param yScale y scale
         * @param zScale z scale
         * @return this builder
         */
        fun scale(xScale: Float, yScale: Float, zScale: Float) = scale(Vector3f(xScale, yScale, zScale))

        /**
         * Sets the scale of the root transform.
         *
         * @param scale the scale vector
         * @return this builder
         * @throws NullPointerException if `scale` is `null`
         */
        fun scale(scale: Vector3f) = apply { this.scale = scale }

        /**
         * Sets the root transform.
         *
         * @param transformation the transformation to use
         * @return this builder
         * @throws NullPointerException if `transformation` is `null`
         */
        fun transform(transformation: Transformation): RootTransformsBuilder {
            translation = transformation.translation
            leftRotation = transformation.leftRotation
            rightRotation = transformation.rightRotation
            scale = transformation.scale

            return this
        }

        /**
         * Sets the origin of the root transform.
         *
         * @param origin the origin vector
         * @return this builder
         * @throws NullPointerException if `origin` is `null`
         */
        fun origin(origin: Vector3f): RootTransformsBuilder {
            originVec = origin
            this.origin = null
            return this
        }

        /**
         * Sets the origin of the root transform.
         *
         * @param origin the origin name
         * @return this builder
         * @throws NullPointerException     if `origin` is `null`
         * @throws IllegalArgumentException if `origin` is not `center`, `corner` or `opposing-corner`
         */
        fun origin(origin: TransformationHelper.TransformOrigin): RootTransformsBuilder {
            this.origin = origin
            originVec = null
            return this
        }

        /**
         * Finish configuring the parent builder
         *
         * @return the parent block model builder
         */
        fun end() = this@ModelBuilder

        fun toJson(): JsonObject {
            // Write the transform to an object
            val transform = JsonObject()

            if (!translation.equals(0f, 0f, 0f)) transform.add("translation", writeVec3(translation))
            if (scale != ONE) transform.add("scale", writeVec3(scale))
            if (!leftRotation.equals(0f, 0f, 0f, 1f)) transform.add("rotation", writeQuaternion(leftRotation))
            if (!rightRotation.equals(0f, 0f, 0f, 1f)) transform.add("post_rotation", writeQuaternion(rightRotation))

            if (origin != null) {
                transform.addProperty("origin", origin!!.serializedName)
            } else if (originVec != null && !originVec!!.equals(0f, 0f, 0f)) {
                transform.add("origin", writeVec3(originVec!!))
            }

            return transform
        }
    }

    companion object {
        private val ONE = Vector3f(1f, 1f, 1f)

        private fun writeVec3(vector: Vector3f): JsonArray {
            val array = JsonArray()
            array.add(vector.x())
            array.add(vector.y())
            array.add(vector.z())
            return array
        }

        private fun writeQuaternion(quaternion: Quaternionf): JsonArray {
            val array = JsonArray()
            array.add(quaternion.x())
            array.add(quaternion.y())
            array.add(quaternion.z())
            array.add(quaternion.w())
            return array
        }
    }
}
