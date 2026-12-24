@file:JvmName("LivingEntityUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity

fun LivingEntity.isInCave(): Boolean = level() is ServerLevel && blockPosition().isInCave(level() as ServerLevel)

internal fun checkAirSpace(level: ServerLevel, center: BlockPos): Int {
    var airBlocks = 0
    val radius = 3

    for (x in -radius..radius) {
        for (y in -1..2) {
            for (z in -radius..radius) {
                val checkPos = center.offset(x, y, z)
                val state = level.getBlockState(checkPos)

                if (state.isAir) {
                    airBlocks++
                }
            }
        }
    }

    return airBlocks
}
