package net.thebrokenscript.brokencore.impl.event

import com.google.common.collect.ImmutableMultimap
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.GameRules
import net.thebrokenscript.brokencore.api.event.StoryEvent
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.impl.event.StoryEvents.events

object StoryEvents {
    private var events = ImmutableMultimap.of<Long, StoryEvent>()
    private var data = StoryEventsData()

    /**
     * Called when the server is starting. This will load the time tracker's data and
     * add all registered [StoryEvent]s to the [events] map.
     */
    fun serverStarting(server: MinecraftServer) {
        val builder = ImmutableMultimap.builder<Long, StoryEvent>()

        for (event in BCRegistries.STORY_EVENTS) {
            for (time in event.times) {
                builder.put(time.toLong(), event)
            }
        }

        data = server.overworld().dataStorage.computeIfAbsent(StoryEventsData.FACTORY, StoryEventsData.NAME)
        events = builder.build()
    }

    /**
     * Tick the story events system.
     */
    fun tick(server: MinecraftServer) {
        if (!server.gameRules.getBoolean(GameRules.RULE_DAYLIGHT)) return

        if (server.playerCount > 0) {
            data.time += 1
            data.setDirty()
        }

        val available = events[data.time]

        for (event in available) {
            if (event.canExecute(server)) event.run(server)
        }
    }

    /**
     * Debug getter of events in the multimap
     */
    fun getEvents(): ImmutableMultimap<Long, StoryEvent> {
        return events
    }

    /**
     * Debug getter of time
     */
    fun getTime() : Long {
        return data.time
    }

    /**
     * Sync Story Timer when players sleep
     */
    @JvmStatic
    fun addSkippedTime(ticks: Long) {
        data.time += ticks
        data.setDirty()
    }

    fun debugSync(level: ServerLevel) {
        data.time = level.dayTime
        data.setDirty()
    }
}