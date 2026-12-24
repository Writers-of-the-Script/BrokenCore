package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.Model
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import org.joml.Vector2i
import org.joml.Vector3f
import java.util.function.BiConsumer
import java.util.function.Function

@ExperimentalAnimationApi
class BedrockModel private constructor (
    private val bones: LinkedHashMap<String, BedrockBonePart>,
    private val root: ModelPart,
    val identifier: String,
    layerFactory: Function<ResourceLocation, RenderType>
) : Model(layerFactory) {

    override fun renderToBuffer(poseStack: PoseStack, buffer: VertexConsumer, packedLight: Int, packedOverlay: Int, color: Int) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color)
    }

    data class BedrockBonePart(val bone: BedrockBone, val part: ModelPart)


    fun forEachBone(func: BiConsumer<String, BedrockBonePart>) {
        bones.forEach(func)
    }

    companion object {
        fun parse(obj: JsonObject, layerFactory: Function<ResourceLocation, RenderType>): BedrockModel {
            val geometry = obj.get("minecraft:geometry").getAsJsonArray().get(0).getAsJsonObject()
            val desc = geometry.get("description").getAsJsonObject()
            val identifier = desc.get("identifier").asString
            val textureWidth = desc.get("texture_width").asInt
            val textureHeight = desc.get("texture_height").asInt
            val textureSize = Vector2i(textureWidth, textureHeight)
            val boneArr = geometry.get("bones").getAsJsonArray()
            val bones = LinkedHashMap<String, BedrockBonePart>()

            val modelData = MeshDefinition()
            val parentMap = LinkedHashMap<String, ArrayList<JsonObject>>()
            for (element in boneArr) {
                val boneObj = element.getAsJsonObject()
                if (boneObj.has("parent")) {
                    val parent = boneObj.get("parent").asString
                    parentMap.putIfAbsent(parent, ArrayList())
                    parentMap[parent]!!.add(boneObj)
                }
            }
            for (element in boneArr) {
                val boneObj = element.getAsJsonObject()
                if (boneObj.has("parent")) continue
                val name = boneObj.get("name").asString
                val pivotArr = if (boneObj.has("pivot")) boneObj.get("pivot").getAsJsonArray() else JsonArray()
                val rotArr = if (boneObj.has("rotation")) boneObj.get("rotation").getAsJsonArray() else JsonArray()
                val pivot = Vector3f(0f, 0f, 0f)
                val rot = Vector3f(0f, 0f, 0f)
                if (pivotArr is JsonArray && !pivotArr.isEmpty) {
                    pivot.set(pivotArr.get(0).asFloat, pivotArr.get(1).asFloat, pivotArr.get(2).asFloat)
                }
                if (rotArr is JsonArray && !rotArr.isEmpty) {
                    rot.set(rotArr.get(0).asFloat, rotArr.get(1).asFloat, rotArr.get(2).asFloat)
                }
                val transform = BedrockTransform(Vector3f(0f, 0f, 0f), Vector3f(1f, 1f, 1f), rot, pivot)
                val cubes = boneObj.get("cubes")
                BedrockBone.parse(
                    if (cubes is JsonElement) cubes.getAsJsonArray() else JsonArray(),
                    name!!,
                    textureSize,
                    transform,
                    modelData.root,
                    parentMap,
                    bones
                )
            }
            val part = modelData.root.bake(textureWidth, textureHeight)
            collectParts(bones, part)
            return BedrockModel(bones, part, identifier, layerFactory)
        }

        private fun collectParts(bones: LinkedHashMap<String, BedrockBonePart>, parent: ModelPart) {
            for (boneName in bones.keys) {
                if (parent.hasChild(boneName)) {
                    val child = parent.getChild(boneName)
                    bones[boneName] = BedrockBonePart(bones[boneName]!!.bone, child)
                    collectParts(bones, child)
                }
            }
        }
    }
}
