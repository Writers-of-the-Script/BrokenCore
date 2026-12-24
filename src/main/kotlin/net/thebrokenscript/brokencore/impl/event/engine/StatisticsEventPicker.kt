package net.thebrokenscript.brokencore.impl.event.engine

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.event.RandomEvent
import net.thebrokenscript.brokencore.impl.config.BCConfigs


/**
 * The V2 event engine. The core principle is an instance weight, which starts at 1 for all events.
 *
 * When an event needs to be executed:
 * - An event is picked by its actual weight (`event.weight / instanceWeight`).
 * - If the event's conditions are met, then execute it.
 * - Otherwise, reroll.
 * - Increment the instance weight.
 */
class StatisticsEventPicker(private val registry: Registry<RandomEvent>) {
    private fun random(
        tracker: EventWeightTracker,
        level: ServerLevel,
        filter: (ResourceKey<RandomEvent>) -> Boolean
    ): Map.Entry<ResourceKey<RandomEvent>, RandomEvent>? {
        val events = registry.entrySet()
            .filter { BCConfigs.server.events.isEnabled(it.key) && filter(it.key) }
        if (events.isEmpty()) return null

        val total = tracker.totalWeight(events)
        var num = if (total > 0f) level.random.nextFloat() * total else level.random.nextFloat() * events.size

        for (entry in events) {
            num -= if (total > 0f) tracker.getWeight(entry) else 1f
            if (num <= 0) return entry
        }

        return events.lastOrNull()
    }

    private fun isValid(
        level: ServerLevel, player: ServerPlayer, event: Map.Entry<ResourceKey<RandomEvent>, RandomEvent>
    ): Boolean = event.value.canExecute(level, player)

    fun pick(
        level: ServerLevel,
        player: ServerPlayer,
        filter: (ResourceKey<RandomEvent>) -> Boolean = { true }
    ): Map.Entry<ResourceKey<RandomEvent>, RandomEvent>? {
        val storage = level.server.overworld().dataStorage
        val tracker = storage.computeIfAbsent(EventWeightTracker.FACTORY, "brokencore_event_weights")
        val reroll = BCConfigs.server.events.rerollEvents

        val tried = mutableSetOf<ResourceKey<RandomEvent>>()
        var event = random(tracker, level) { filter(it) && it !in tried } ?: return null

        while (!isValid(level, player, event)) {
            if (!reroll) return null
            tried += event.key
            event = random(tracker, level) { filter(it) && it !in tried } ?: return null
        }

        tracker.incWeight(event)

        if (BCConfigs.server.events.eventDebug) {
            player.sendSystemMessage("selected ${event.key.location().path}".c.green)
        }

        return event
    }
}
