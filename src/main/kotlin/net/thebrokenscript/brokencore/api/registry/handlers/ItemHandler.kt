package net.thebrokenscript.brokencore.api.registry.handlers

import net.minecraft.client.color.item.ItemColor
import net.thebrokenscript.brokencore.api.registry.objects.ItemEntry

/**
 * Handles specific item-related functions, like registering [ItemColor] handlers.
 */
object ItemHandler {
    /**
     * A map of [ItemEntry]s to [ItemColor] handlers that are waiting to be registered.
     */
    internal val colorHandlers = mutableMapOf<ItemEntry<*>, () -> ItemColor>()

    /**
     * Push all [ItemColor] handlers to the [Consumer].
     */
    // TODO: Actually invoke this lol
    fun apply(cons: Consumer) {
        colorHandlers.forEach { (entry, handler) -> cons.color(entry, handler) }
    }

    /**
     * A consumer for registering things for the [ItemHandler].
     */
    interface Consumer {
        /**
         * Register a [ItemColor] handler for a [ItemEntry] to whatever loader-specific registry exists for them.
         */
        fun color(entry: ItemEntry<*>, handler: () -> ItemColor)
    }
}
