package net.thebrokenscript.brokencore.impl.client

import net.minecraft.client.renderer.RenderType

object LiveChunkLayers {
    private class Snapshot(val from: List<RenderType>, val array: Array<RenderType>)

    @Volatile
    private var snapshot = Snapshot(emptyList(), emptyArray())

    @JvmStatic
    fun list(): List<RenderType> = RenderType.chunkBufferLayers()

    @JvmStatic
    fun array(): Array<RenderType> {
        val list = RenderType.chunkBufferLayers()
        val s = snapshot
        if (s.from === list) return s.array
        return Snapshot(list, list.toTypedArray()).also { snapshot = it }.array
    }
}