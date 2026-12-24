package net.thebrokenscript.brokencore.api.registry.handlers

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.world.level.block.entity.BlockEntity
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntityEntry
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

/**
 * Handles client-side loader-specific [BlockEntity]-related functions, like registering renderers.
 */
@SideOnly(Side.CLIENT)
object ClientBlockEntityHandler {
    /**
     * Renderers waiting for the loader. Empty once [pushRenderers] has run
     */
    private val pending = mutableListOf<BlockEntityRendererInfo<*>>()

    /** The loader's consumer, set by [pushRenderers]. */
    private var consumer: Consumer? = null

    /**
     * Queue a renderer, or register it right away if the loader is already accepting registrations.
     */
    fun add(info: BlockEntityRendererInfo<*>) = synchronized(this) {
        val c = consumer
        if (c != null) info.push(c) else pending += info
    }

    /**
     * Push all queued renderers to the [Consumer] and keep using it for renderers added later.
     */
    fun pushRenderers(cons: Consumer) = synchronized(this) {
        consumer = cons
        pending.forEach { it.push(cons) }
        pending.clear()
    }

    /**
     * Information about a block entity renderer. This is only used to make Kotlin's strict generics system happy, otherwise I'd just use pairs.
     */
    @SideOnly(Side.CLIENT)
    class BlockEntityRendererInfo<T : BlockEntity>(
        private val entry: BlockEntityEntry<T>, private val renderer: () -> BlockEntityRendererProvider<T>
    ) {
        fun push(cons: Consumer) = cons.renderer(entry, renderer)
    }

    /**
     * A consumer for data given to it by the [ClientBlockEntityHandler].
     */
    @SideOnly(Side.CLIENT)
    interface Consumer {
        /**
         * Register a renderer for an [BlockEntityEntry] to whatever loader-specific registry exists for them.
         */
        fun <T : BlockEntity> renderer(
            entry: BlockEntityEntry<T>, renderer: () -> BlockEntityRendererProvider<T>
        )
    }
}
