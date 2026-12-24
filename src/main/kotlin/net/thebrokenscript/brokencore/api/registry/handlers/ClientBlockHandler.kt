package net.thebrokenscript.brokencore.api.registry.handlers

import net.minecraft.client.color.block.BlockColor
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntry
import java.util.concurrent.ConcurrentHashMap

/**
 * Handles specific block-related functions, like registering [RenderType]s and [BlockColor] handlers for blocks.
 */
object ClientBlockHandler {
    @JvmField
    val renderTypes: MutableMap<ResourceLocation, () -> RenderType> = ConcurrentHashMap()

    private val colorHandlers = linkedMapOf<BlockEntry<*>, () -> BlockColor>()
    private var colorConsumer: Consumer? = null

    /**
     * Add a [BlockColor] handler. Queued until [pushColorHandlers], registered immediately after.
     */
    @JvmStatic
    @Synchronized
    fun addColorHandler(entry: BlockEntry<*>, handler: () -> BlockColor) {
        val cons = colorConsumer
        if (cons != null) cons.color(entry, handler) else colorHandlers[entry] = handler
    }

    /**
     * Push all waiting color handlers to the [Consumer]; later ones go to it directly.
     *
     * @param live `false` if the consumer is only valid during this call (e.g. a one-shot loader event);
     * later handlers are then queued again instead.
     */
    @JvmOverloads
    @Synchronized
    fun pushColorHandlers(cons: Consumer, live: Boolean = true) {
        colorHandlers.forEach { (entry, handler) -> cons.color(entry, handler) }
        colorHandlers.clear()
        colorConsumer = if (live) cons else null
    }

    interface Consumer {
        /**
         * Register a [BlockColor] handler for a [BlockEntry] to whatever loader-specific registry exists for them.
         */
        fun color(entry: BlockEntry<*>, handler: () -> BlockColor)
    }
}
