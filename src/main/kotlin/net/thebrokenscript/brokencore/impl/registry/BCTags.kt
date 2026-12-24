package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.core.registries.Registries
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Blocks
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.platform.PlatformTags
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCTags {
    @JvmField
    val ANY_BIOME: TagKey<Biome> = TagKey.create(Registries.BIOME, BCApi.id("any"))

    @JvmField
    val ICE = BCReg.tag(Registries.BLOCK, "ice") {
        this += arrayOf(Blocks.ICE, Blocks.PACKED_ICE, Blocks.FROSTED_ICE, Blocks.BLUE_ICE)
    }

    @JvmField
    val TRANSPARENT = BCReg.tag(Registries.BLOCK, "transparent") {
        this += arrayOf(
            PlatformTags.glassBlocks,
            PlatformTags.glassPanes,
            PlatformTags.fences,
            PlatformTags.fenceGates,
            this@BCTags.ICE,
            BlockTags.LEAVES
        )
    }
}