@file:JvmName("VoxelShapeUtil")

package net.thebrokenscript.brokencore.api.dsl

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.joml.Quaterniond
import org.joml.Vector3d
import org.joml.Vector3f
import java.util.EnumMap
import kotlin.math.round


fun VoxelShape.randomPosition(): Vec3? {
    val aabb = toAabbs().randomOrNull() ?: return null
    val x = Mth.lerp(Math.random(),aabb.minX, aabb.maxX)
    val y = Mth.lerp(Math.random(),aabb.minY, aabb.maxY)
    val z = Mth.lerp(Math.random(),aabb.minZ, aabb.maxZ)
    return Vec3(x, y, z)
}
fun VoxelShape.randomBottomPosition(): Vec3? {
    val aabb = toAabbs().randomOrNull() ?: return null
    val x = Mth.lerp(Math.random(),aabb.minX, aabb.maxX)
    val y = aabb.minY
    val z = Mth.lerp(Math.random(),aabb.minZ, aabb.maxZ)
    return Vec3(x, y, z)
}
fun VoxelShape.randomBlockPos(): BlockPos? {
    val pos = randomPosition() ?: return null
    return BlockPos(
        round(pos.x).toInt(),
        round(pos.y).toInt(),
        round(pos.z).toInt(),
    )
}
fun VoxelShape.randomBottomBlockPos(): BlockPos? {
    val pos = randomBottomPosition() ?: return null
    return BlockPos(
        round(pos.x).toInt(),
        round(pos.y).toInt(),
        round(pos.z).toInt(),
    )
}
fun VoxelShape.generateRotations() = EnumMap<Direction, VoxelShape>(buildMap {
    fun rotateBox(dir: Direction, x1: Double, y1: Double, z1: Double, x2: Double, y2: Double, z2: Double): VoxelShape {
        val q = Quaterniond(dir.quaternion)
        val mi = Vector3d(x1, y1, z1).sub(0.5,0.5,0.5).rotate(q).add(0.5,0.5,0.5)
        val mx = Vector3d(x2, y2, z2).sub(0.5,0.5,0.5).rotate(q).add(0.5,0.5,0.5)
        val minX = kotlin.math.min(mi.x, mx.x)
        val minY = kotlin.math.min(mi.y, mx.y)
        val minZ = kotlin.math.min(mi.z, mx.z)
        val maxX = kotlin.math.max(mi.x, mx.x)
        val maxY = kotlin.math.max(mi.y, mx.y)
        val maxZ = kotlin.math.max(mi.z, mx.z)
        return Shapes.box(minX, minY, minZ, maxX, maxY, maxZ)
    }
    for (dir in Direction.entries) {
        var shape = Shapes.empty()
        forAllBoxes { d, d1, d2, d3, d4, d5 ->
            shape = Shapes.joinUnoptimized(shape, rotateBox(dir, d, d1, d2, d3, d4, d5), BooleanOp.OR)
        }
        put(dir, shape)
    }
})



fun VoxelShape.renderLines(buffer: MultiBufferSource, poseStack: PoseStack, r: Float, g: Float, b: Float) {
    forAllEdges { x1, y1, z1, x2, y2, z2 ->

        val buf = buffer.getBuffer(RenderType.lines())
        val n1 = Vector3f((x1 - x2).toFloat(), (y1 - y2).toFloat(), (z1 - z2).toFloat())
        val n2 = Vector3f((x2 - x1).toFloat(), (y2 - y1).toFloat(), (z2 - z1).toFloat())
        buf.addVertex(poseStack.last(), x1.toFloat(), y1.toFloat(), z1.toFloat()).setColor(r, g, b, 1f).setNormal(n1.x, n1.y, n1.z)
        buf.addVertex(poseStack.last(),x2.toFloat(), y2.toFloat(), z2.toFloat()).setColor(r, g, b, 1f).setNormal(n2.x, n2.y, n2.z)
    }
}

fun Collection<BlockPos>.toVoxelShape(): VoxelShape {
    var shape = Shapes.empty()
    forEach {
        shape = Shapes.or(shape, Shapes.create(AABB(it)))
    }
    return shape
}
