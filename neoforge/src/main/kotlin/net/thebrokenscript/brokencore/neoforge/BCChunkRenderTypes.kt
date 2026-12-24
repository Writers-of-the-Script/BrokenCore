package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.client.ChunkRenderTypeSet
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderTypes
import java.util.concurrent.ConcurrentHashMap

object BCChunkRenderTypes {
    private val cache = ConcurrentHashMap<RenderType, ChunkRenderTypeSet>()

    private fun setOf(rt: RenderType): ChunkRenderTypeSet = cache.computeIfAbsent(rt, ChunkRenderTypeSet::of)

    @JvmStatic
    operator fun get(state: BlockState): ChunkRenderTypeSet? =
        BlockRenderTypes.forState(state)?.let(::setOf)

    @JvmStatic
    operator fun get(id: ResourceLocation): ChunkRenderTypeSet? =
        BlockRenderTypes.map[id]?.let(::setOf)
}
