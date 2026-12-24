@file:JvmName("BoundingBoxUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.AABB
import kotlin.math.ceil
import kotlin.math.floor

val BoundingBox.minPos get() = BlockPos(minX(), minY(), minZ())
val BoundingBox.maxPos get() = BlockPos(maxX(), maxY(), maxZ())

val BoundingBox.positions: List<BlockPos>
    get() {
        val list = mutableListOf<BlockPos>()

        for (x in minX()..maxX()) {
            for (y in minY()..maxY()) {
                for (z in minZ()..maxZ()) {
                    list.add(BlockPos(x, y, z))
                }
            }
        }

        return list
    }

fun BoundingBox.forEachPos(callback: (BlockPos) -> Unit) {
    for (x in minX()..maxX()) {
        for (y in minY()..maxY()) {
            for (z in minZ()..maxZ()) {
                callback(BlockPos(x, y, z))
            }
        }
    }
}

fun BoundingBox.forEachSteppedPos(step: Int, callback: (BlockPos) -> Unit) =
    forEachSteppedPos(step, step, step, callback)

fun BoundingBox.forEachSteppedPos(stepX: Int, stepY: Int, stepZ: Int, callback: (BlockPos) -> Unit) {
    val startX = floor(minX().toDouble() / stepX).toInt() * stepX
    val startY = floor(minY().toDouble() / stepY).toInt() * stepY
    val startZ = floor(minZ().toDouble() / stepZ).toInt() * stepZ
    val xCount = ceil(xSpan.toDouble() / stepX).toInt()
    val yCount = ceil(ySpan.toDouble() / stepY).toInt()
    val zCount = ceil(zSpan.toDouble() / stepZ).toInt()
    repeat(xCount) { xOfs ->
        repeat(yCount) { yOfs ->
            repeat(zCount) { zOfs ->
                callback(BlockPos(
                    startX + stepX * xOfs,
                    startY + stepY * yOfs,
                    startZ + stepZ * zOfs,
                ))
            }
        }
    }
}

fun BoundingBox(from: BlockPos, to: BlockPos): BoundingBox = BoundingBox.fromCorners(from, to)

val BoundingBox.aabb
    get() = AABB(
        minX().toDouble(), minY().toDouble(), minZ().toDouble(), maxX().toDouble(), maxY().toDouble(), maxZ().toDouble()
    )
fun BoundingBox.expand(amount: Int) = expand(amount, amount, amount)
fun BoundingBox.expand(x: Int, y: Int, z: Int) = BoundingBox(
    minX() - x, minY() - y, minZ() - z, maxX() + x, maxY() + y, maxZ() + z
)
