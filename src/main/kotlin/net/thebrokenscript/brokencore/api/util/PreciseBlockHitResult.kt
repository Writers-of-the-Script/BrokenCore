package net.thebrokenscript.brokencore.api.util

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

class PreciseBlockHitResult(location: Vec3, val hitPos: Vec3?, direction: Direction?, blockPos: BlockPos?, inside: Boolean, private val type: Type) : BlockHitResult(location, direction, blockPos, inside) {
    override fun getType() = type
}