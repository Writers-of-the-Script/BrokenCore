package net.thebrokenscript.brokencore.api.client.blocks

import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.concurrent.ConcurrentHashMap
import kotlin.jvm.optionals.getOrNull

object BlockRenderTypes {
    @JvmField
    val map = mutableMapOf<ResourceLocation, RenderType>()

    private class StateRule(val filter: (BlockState) -> Boolean, val type: RenderType)

    private val stateRules = HashMap<ResourceLocation, MutableList<StateRule>>()

    private val NONE = Any()
    private val stateCache = ConcurrentHashMap<BlockState, Any>()

    @Suppress("DEPRECATION")
    fun <B : Block> register(block: B, rt: RenderType) {
        map[block.builtInRegistryHolder().key().location()] = rt
        stateCache.clear()
    }

    fun <B : Block> register(block: Holder<B>, rt: RenderType) {
        map[block.unwrapKey().getOrNull()!!.location()] = rt
        stateCache.clear()
    }

    fun register(block: ResourceLocation, rt: RenderType) {
        map[block] = rt
        stateCache.clear()
    }

    fun registerStates(block: ResourceLocation, filter: (BlockState) -> Boolean, rt: RenderType) {
        stateRules.getOrPut(block, ::mutableListOf) += StateRule(filter, rt)
        stateCache.clear()
    }

    fun registerStates(block: Holder<out Block>, filter: (BlockState) -> Boolean, rt: RenderType) =
        registerStates(block.unwrapKey().getOrNull()!!.location(), filter, rt)

    @JvmStatic
    fun forState(state: BlockState): RenderType? {
        val hit = stateCache.computeIfAbsent(state) { s ->
            val id = s.blockHolder.unwrapKey().getOrNull()?.location() ?: return@computeIfAbsent NONE
            stateRules[id]?.firstOrNull { it.filter(s) }?.type ?: map[id] ?: NONE
        }
        return hit as? RenderType
    }

    @JvmStatic
    fun invalidate() = stateCache.clear()
}