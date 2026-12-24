package net.thebrokenscript.brokencore.api.platform

import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import java.util.*

@ForceRuntimeInit
interface PlatformTags {
    val ores: TagKey<Block>
    val glassBlocks: TagKey<Block>
    val glassPanes: TagKey<Block>
    val fences: TagKey<Block>
    val fenceGates: TagKey<Block>

    @ForceRuntimeInit
    companion object : PlatformTags by ServiceLoader.load(PlatformTags::class.java).first()
}
