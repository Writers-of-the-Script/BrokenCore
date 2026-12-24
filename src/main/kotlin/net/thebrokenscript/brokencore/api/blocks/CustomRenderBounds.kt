package net.thebrokenscript.brokencore.api.blocks

import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.AABB

interface CustomRenderBounds {
    fun bcRenderBounds(be: BlockEntity): AABB
}