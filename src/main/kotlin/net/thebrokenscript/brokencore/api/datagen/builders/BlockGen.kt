package net.thebrokenscript.brokencore.api.datagen.builders

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block

object BlockGen {
    fun blockId(block: Block): ResourceLocation = BuiltInRegistries.BLOCK.getKey(block)
}
