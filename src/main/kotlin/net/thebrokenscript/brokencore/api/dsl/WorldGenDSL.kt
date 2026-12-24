@file:JvmName("WorldGenUtil")
package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.world.level.chunk.ChunkAccess
import net.thebrokenscript.brokencore.api.util.CuboidBlockIterator

fun ChunkAccess.iterate(yRange: IntRange, action: (pos: BlockPos) -> Unit) {
    val mi = BlockPos(pos.worldPosition.x, yRange.first, pos.worldPosition.z)
    val mx = BlockPos(pos.worldPosition.x + 16, yRange.last, pos.worldPosition.z + 16)
    val iter = CuboidBlockIterator(mi, mx)
    for (pos in iter) action(pos)
}
fun ChunkAccess.posWithY(y: Int) = BlockPos(pos.worldPosition.x, y, pos.worldPosition.z)
