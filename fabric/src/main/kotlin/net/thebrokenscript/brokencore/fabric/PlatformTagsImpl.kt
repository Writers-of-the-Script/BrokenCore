package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.platform.PlatformTags

class PlatformTagsImpl : PlatformTags {
    override val ores: TagKey<Block> = ConventionalBlockTags.ORES
    override val glassBlocks: TagKey<Block> = ConventionalBlockTags.GLASS_BLOCKS
    override val glassPanes: TagKey<Block> = ConventionalBlockTags.GLASS_PANES
    override val fences: TagKey<Block> = ConventionalBlockTags.FENCES
    override val fenceGates: TagKey<Block> = ConventionalBlockTags.FENCE_GATES
}