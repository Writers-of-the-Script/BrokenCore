package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.client.model.geom.builders.PartDefinition
import net.thebrokenscript.brokencore.api.animation.BedrockModel.BedrockBonePart
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import net.thebrokenscript.brokencore.impl.mixin.client.features.animation.PartDefinitionAccessor
import org.joml.Vector2ic
import org.joml.Vector3f


@ExperimentalAnimationApi
data class BedrockBone(val name: String, val transform: BedrockTransform) {
    companion object {
        fun parse(
            cubes: JsonArray,
            parentName: String,
            textureSize: Vector2ic,
            transform: BedrockTransform,
            parentPart: PartDefinition,
            parentMap: LinkedHashMap<String, ArrayList<JsonObject>>,
            partMap: LinkedHashMap<String, BedrockBonePart>
        ): BedrockBonePart {
            var i = 0

            for (element in cubes) {
                val cuboid = BedrockCuboid.parse(element.getAsJsonObject(), textureSize)

                val name = "cube:${run {
                    val accessor = parentPart as PartDefinitionAccessor

                    while (accessor.`bc$getChildren`().containsKey(i.toString())) i += 1
                    i.toString()
                }}-$parentName"
                i += 1
                val tf = cuboid.transform!!.copy()
                tf.position.set(0f)
                tf.pivot.set(0f)
                val part = parentPart.addOrReplaceChild(name, cuboid.toBuilder(), tf.toModelTransform())
                val bone = BedrockBone(name, tf)
                val bonePart = BedrockBonePart(bone, part.bake(textureSize.x(), textureSize.y()))
                partMap[name] = bonePart

//                cuboid.toBuilder().cubes.forEach {
//                    val part = ModelPart(listOf(it.bake(textureSize.x(), textureSize.y())), mapOf())
//                    println("?f${cuboid.transform}")
//                    val pose = PartPose.offsetAndRotation(
//                        (cuboid.transform!!.position.x + transform.pivot.x) / 16f,
//                        (cuboid.transform.position.y + transform.pivot.y) / 16f,
//                        (cuboid.transform.position.z + transform.pivot.z) / 16f,
//                        cuboid.transform.rotation.x,
//                        cuboid.transform.rotation.y,
//                        cuboid.transform.rotation.z,
//                    )
//                    part.initialPose = pose
//                    part.loadPose(pose)
//                    parts.add(part)
//                }

//       fun toRad(ang: Float) = ang * (3.141593f / 180f)
//            part.initialPose = PartPose.offsetAndRotation(
//                transform.position.x,
//                transform.position.y,
//                transform.position.z,
//                toRad(transform.rotation.x),
//                toRad(transform.rotation.y),
//                toRad(transform.rotation.z),
//            )
            }
            for (name in parentMap.keys) {
                val children: ArrayList<JsonObject> = parentMap[name]!!
                for (child in children) {
                    if (parentName == name) {
                        val subName = child.get("name").asString
                        val subCubes = if (child.has("cubes")) child.get("cubes").getAsJsonArray() else JsonArray()
                        val pivotArr = if (child.has("pivot")) child.get("pivot").getAsJsonArray() else JsonArray()
                        val rotArr = if (child.has("rotation")) child.get("rotation").getAsJsonArray() else JsonArray()
                        val scaleArr = if (child.has("scale")) child.get("scale").getAsJsonArray() else JsonArray()
                        val posArr = if (child.has("position")) child.get("position").getAsJsonArray() else JsonArray()
                        val pivot = Vector3f(0f, 0f, 0f)
                        val rot = Vector3f(0f, 0f, 0f)
                        val pos = Vector3f(0f, 0f, 0f)
                        val scale = Vector3f(0f, 0f, 0f)
                        if (pivotArr is JsonArray && !pivotArr.isEmpty) {
                            pivot.set(
                                pivotArr.get(0).asFloat, pivotArr.get(1).asFloat, pivotArr.get(2).asFloat
                            )
                        }
                        if (rotArr is JsonArray && !rotArr.isEmpty) {
                            rot.set(rotArr.get(0).asFloat, rotArr.get(1).asFloat, rotArr.get(2).asFloat)
                        }
                        if (posArr is JsonArray && !posArr.isEmpty) {
                            pos.set(posArr.get(0).asFloat, posArr.get(1).asFloat, posArr.get(2).asFloat)
                        }
                        if (scaleArr is JsonArray && !scaleArr.isEmpty) {
                            scale.set(scaleArr.get(0).asFloat, scaleArr.get(1).asFloat, scaleArr.get(2).asFloat)
                        }
                        val tf = BedrockTransform(pos, scale, rot, pivot)
                        partMap[parentName] =
                            parse(subCubes, subName, textureSize, tf, parentPart, parentMap, partMap)
                    }
                }
            }
            val part = parentPart.bake(textureSize.x(), textureSize.y())
//            parts.forEach { (string, definition) ->
//
//                val p = definition.first.bake(textureSize.x(), textureSize.y())
//                val bone = BedrockBone(boneName, definition.second)
//                val bonePart = BedrockBonePart(bone, p)
//                partMap[boneName] = bonePart
//            }
//            var i = 0
//            for (p in parts) {
//                while (part.children.containsKey(i.toString())) i += 1
//                part.children[i.toString()] = p
//            }
            val bone = BedrockBone(parentName, transform)
            val bonePart = BedrockBonePart(bone, part)
            partMap[parentName] = BedrockBonePart(bone, part)
            return bonePart
        }
    }
}
