package net.thebrokenscript.brokencore.api.registry.builders.interfaces

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.registry.BrokenReg

interface VanillaBlockTagEnum {
    val tag: TagKey<Block>?
    fun add(owner: BrokenReg, block: Block) {
        tag?.let {
            tag -> owner.vanillaTag(Registries.BLOCK, tag.location.path) {
                add(block)
            }
        }
    }
}