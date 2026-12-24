package net.thebrokenscript.brokencore.neoforge

import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.common.Tags
import net.thebrokenscript.brokencore.api.platform.PlatformTags

class PlatformTagsImpl : PlatformTags {
    override val ores: TagKey<Block> = Tags.Blocks.ORES
    override val glassBlocks: TagKey<Block> = Tags.Blocks.GLASS_BLOCKS
    override val glassPanes: TagKey<Block> = Tags.Blocks.GLASS_PANES
    override val fences: TagKey<Block> = Tags.Blocks.FENCES
    override val fenceGates: TagKey<Block> = Tags.Blocks.FENCE_GATES
}