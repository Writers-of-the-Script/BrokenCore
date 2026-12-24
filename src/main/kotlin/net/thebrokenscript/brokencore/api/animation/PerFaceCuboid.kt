package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.core.Direction
import net.minecraft.util.FastColor
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import org.joml.Matrix4f
import org.joml.Vector2f
import org.joml.Vector2ic
import org.joml.Vector3f
import org.joml.Vector4f

@ExperimentalAnimationApi
data class PerFaceCuboid(val originX: Float, val originY: Float, val originZ: Float, val dimensionX: Float, val dimensionY: Float, val dimensionZ: Float, val mirror: Boolean, val visibleFaces: Map<Direction, Vector4f>) : ModelPart.Cube(0,0, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, 0f, 0f, 0f, mirror, 1f,1f, visibleFaces.keys) {

    private val quadData : MutableMap<Direction, QuadData> = mutableMapOf()
    init {

        operator fun Vector3f.get(x: Float, y: Float, z: Float) = set(x, y, z)
        for (entry in visibleFaces.entries) {
            var uvMin = Vector2f(entry.value.x, entry.value.y)
            var uvMax = Vector2f(entry.value.z, entry.value.w)

            val dir = entry.key
            var v1 = Vector3f(0f,0f,0f)
            var v2 = Vector3f(0f,0f,0f)
            var v3 = Vector3f(0f,0f,0f)
            var v4 = Vector3f(0f,0f,0f)
            when(dir) {
                Direction.UP -> {
                    v1[minX, maxY, minZ]
                    v2[minX, maxY, maxZ]
                    v3[maxX, maxY, maxZ]
                    v4[maxX, maxY, minZ]
                }
                Direction.DOWN -> {
                    v1[maxX, minY, minZ]
                    v2[maxX, minY, maxZ]
                    v3[minX, minY, maxZ]
                    v4[minX, minY, minZ]
                }
                Direction.NORTH -> {
                    v1[maxX, minY, minZ]
                    v2[maxX, maxY, minZ]
                    v3[minX, maxY, minZ]
                    v4[minX, minY, minZ]
                }
                Direction.SOUTH -> {
                    v1[minX, minY, maxZ]
                    v2[minX, maxY, maxZ]
                    v3[maxX, maxY, maxZ]
                    v4[maxX, minY, maxZ]
                }
                Direction.EAST -> {
                    v1[maxX, minY, minZ]
                    v2[maxX, maxY, minZ]
                    v3[maxX, maxY, maxZ]
                    v4[maxX, minY, maxZ]
                }
                Direction.WEST -> {
                    v1[minX, minY, maxZ]
                    v2[minX, maxY, maxZ]
                    v3[minX, maxY, minZ]
                    v4[minX, minY, minZ]
                }
            }
            quadData[dir] = QuadData(v1, v2, v3, v4, uvMin, uvMax)
        }
    }

    override fun compile(pose: PoseStack.Pose, buffer: VertexConsumer, packedLight: Int, packedOverlay: Int, color: Int) {
        val matrix4f = Matrix4f(pose.pose())
        val vector3f = Vector3f()
        for (entry in quadData) {
            val dir = entry.key
            val quad = entry.value
            val normal = pose.transformNormal(dir.step(), vector3f)
            quad.forEach { pos, uv ->
                val vertex = matrix4f.transformPosition(Vector3f(pos.x, pos.y, pos.z))

                buffer.addVertex(vertex.x, vertex.y, vertex.z, FastColor.ARGB32.colorFromFloat(1f,1f,1f,1f), uv.x, uv.y, packedLight, packedOverlay, normal.x, normal.y, normal.z)
            }
        }
    }
    private data class QuadData(val v1: Vector3f, val v2: Vector3f, val v3: Vector3f, val v4: Vector3f, val uvMin : Vector2f, val uvMax : Vector2f) {
        fun forEach(consumer: (Vector3f, Vector2f) -> Unit) {
            consumer.invoke(v1, uvMax)
            consumer.invoke(v2, Vector2f(uvMax.x, uvMin.y))
            consumer.invoke(v3, uvMin)
            consumer.invoke(v4, Vector2f(uvMin.x, uvMax.y))
        }
    }



    companion object {
        fun parse(cuboidObject: JsonObject, transform: BedrockTransform, textureSize: Vector2ic): PerFaceCuboid {
            fun JsonArray.toVec2f(): Vector2f {
                return Vector2f(this.get(0).asFloat, this.get(1).asFloat)
            }
            val dirMap = mutableMapOf<Direction, Vector4f>()
            for (dir in Direction.entries) {
                val name = dir.serializedName
                val uvObj = cuboidObject.get("uv")?.asJsonObject?.get(name)?.asJsonObject
                if (uvObj != null) {
                    val uvMin = uvObj.get("uv").asJsonArray.toVec2f()
                    val uvMax = Vector2f(uvMin).add(uvObj.get("uv_size").asJsonArray.toVec2f())
                    dirMap[dir] = Vector4f(uvMin.x / textureSize.x(), uvMin.y / textureSize.y(), uvMax.x / textureSize.x(), uvMax.y / textureSize.y())
                }
            }
            // these arent magic numbers minecraft's model system is just weird

            val pv = Vector3f(transform.pivot).div(16f)
            val p = Vector3f(transform.position).div(16f)
            fun toRad(ang: Float) = ang * 3.141593f / 180f

            val s = Vector3f(transform.scale).div(16f)

            return PerFaceCuboid(p.x, p.y, p.z, s.x, s.y, s.z, false, dirMap)
        }
    }

}