package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import org.joml.Vector2i
import org.joml.Vector2ic
import org.joml.Vector3f

@JvmRecord
@ExperimentalAnimationApi
data class BedrockCuboid(val transform: BedrockTransform?, val uv: Vector2ic?, val perFace: Boolean, val perFaceCuboid: PerFaceCuboid? = null) {
    fun toBuilder(): CubeListBuilder {
        val builder = CubeListBuilder()

        val pos = Vector3f(transform!!.pivot)
        val scale = transform.scale
//        val rot = Vector3f(transform.rotation) dont remove because i might need it at some point
//        val mat = Matrix4f().identity()
//        mat.translate(pos)
//        val x = Axis.XP.rotationDegrees(rot.x + 180)
//        val y = Axis.YP.rotationDegrees(rot.y + 180)
//        val z = Axis.ZP.rotationDegrees(rot.z + 180)
//        val q = x.mul(y).mul(z)
//        mat.rotateAround(q, 0f, 0f, 0f)
//        val ofs = Vector3f(0f).mulPosition(mat)
        if (perFace) {
            builder.cubes.add(BakedCubeDefinition(perFaceCuboid!!))
            return builder
        }
        return builder.texOffs(uv!!.x(), uv.y()).addBox(pos.x, pos.y, pos.z, scale.x, scale.y, scale.z)
    }

    companion object {
        fun parse(cuboidObject: JsonObject, textureSize: Vector2ic): BedrockCuboid {
            val transform = parseTransform(cuboidObject)
            val uvJson = cuboidObject.get("uv")
            return when(uvJson) {
                is JsonArray -> parseBox(cuboidObject, transform)
                else -> parsePerFace(cuboidObject, transform, textureSize)
            }
        }

        private fun parseTransform(cuboidObject: JsonObject): BedrockTransform {
            val pos = Vector3f(0f, 0f, 0f)
            val rot = Vector3f(0f, 0f, 0f)
            val size = Vector3f(0f, 0f, 0f)
            val pivot = Vector3f(0f, 0f, 0f)

            val originJson = cuboidObject.get("origin")
            val rotationJson = cuboidObject.get("rotation")
            val pivotJson = cuboidObject.get("pivot")
            val sizeJson = cuboidObject.get("size")
            if (originJson is JsonArray) {
                pos.x = originJson.get(0).asFloat
                pos.y = originJson.get(1).asFloat
                pos.z = originJson.get(2).asFloat
            }
            if (rotationJson is JsonArray) {
                rot.x = 180f - rotationJson.get(0).asFloat
                rot.y = 180f - rotationJson.get(1).asFloat
                rot.z = 180f - rotationJson.get(2).asFloat
            }
            if (pivotJson is JsonArray) {
                pivot.x = pivotJson.get(0).asFloat
                pivot.y = pivotJson.get(1).asFloat
                pivot.z = pivotJson.get(2).asFloat
            }
            if (sizeJson is JsonArray) {
                size.x = sizeJson.get(0).asFloat
                size.y = sizeJson.get(1).asFloat
                size.z = sizeJson.get(2).asFloat
            }
            return BedrockTransform(pos, size, rot, pivot)
        }

        private fun parsePerFace(cuboidObject: JsonObject, transform: BedrockTransform, textureSize: Vector2ic): BedrockCuboid {
            return BedrockCuboid(transform, null, true, PerFaceCuboid.parse(cuboidObject, transform, textureSize))
        }

        private fun parseBox(cuboidObject: JsonObject, transform: BedrockTransform): BedrockCuboid {
            val uv = Vector2i(0, 0)
            val uvJson = cuboidObject.get("uv")
            if (uvJson is JsonArray) {
                uv.x = uvJson.get(0).asInt
                uv.y = uvJson.get(1).asInt
            }
            return BedrockCuboid(transform, uv, false)
        }

    }
}
