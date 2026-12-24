package net.thebrokenscript.brokencore.api.engine

import net.minecraft.resources.ResourceKey
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.dsl.gray
import net.thebrokenscript.brokencore.api.dsl.italic
import net.thebrokenscript.brokencore.api.event.RandomEvent
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import net.thebrokenscript.brokencore.impl.event.engine.EventSchedule
import net.thebrokenscript.brokencore.impl.event.engine.StatisticsEventPicker

// TODO: Re-do docs
object EventEngine {
    private val executor = StatisticsEventPicker(BCRegistries.EVENT)

    private var populatedNamespaces: Set<String>? = null

    private fun hasEvents(namespace: String): Boolean {
        val cached =
            populatedNamespaces ?: BCRegistries.EVENT
                .keySet()
                .mapTo(mutableSetOf()) { it.namespace }
                .also { populatedNamespaces = it }

        return namespace in cached
    }

    fun invalidateNamespaceCache() {
        populatedNamespaces = null
    }

    fun forceExecute(player: ServerPlayer): Map.Entry<ResourceKey<RandomEvent>, RandomEvent>? =
        executor.pick(player.serverLevel(), player)?.also { it.value.run(player.serverLevel(), player) }

    fun tick(server: MinecraftServer) {
        if (!BCConfigs.server.events.enableRandomEvents) return
        if (server.playerList.playerCount <= 0) return

        val overworld = server.overworld()
        val gameTime = overworld.gameTime

        for (control in EngineControl.all().values) {
            if (!hasEvents(control.namespace)) continue

            val schedule = overworld.dataStorage.computeIfAbsent(
                EventSchedule.FACTORY, EventSchedule.idFor(control.namespace)
            )

            // To Redstone: Null getting certain events is intended, for example there are events exclusive to him (achievements for example), so keep it like this please.
            val player = server.playerList.players.random()
            val level = player.serverLevel()
            val perDay = control.eventFrequency(level) * Level.TICKS_PER_DAY * control.globalEventWeight(level)

            if (!schedule.isDue(gameTime, perDay, level.random)) continue

            if (!control.enableEvents(level)) {
                schedule.skip(gameTime)
                continue
            }

            val event = executor.pick(level, player) { it.location().namespace == control.namespace }

            if (event == null) {
                schedule.skip(gameTime)
                continue
            }

            if (BCConfigs.server.events.eventDebug) {
                player.sendSystemMessage("Trying to execute event ${event.key.location()}".c.italic.gray)
            }

            event.value.run(level, player)
            schedule.consume(gameTime)
        }
    }
}