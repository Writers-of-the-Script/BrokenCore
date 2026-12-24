package net.thebrokenscript.brokencore.impl.commands

import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.ResourceLocationArgument
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.commands.SuggestingArgument
import net.thebrokenscript.brokencore.api.dsl.*
import net.thebrokenscript.brokencore.api.engine.EngineControl
import net.thebrokenscript.brokencore.api.engine.EventEngine
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import net.thebrokenscript.brokencore.impl.event.StoryEvents
import net.thebrokenscript.brokencore.impl.event.StoryEvents.getEvents
import net.thebrokenscript.brokencore.impl.event.engine.EventSchedule
import kotlin.jvm.optionals.getOrNull

object EventCommands {
    fun CommandDSL<CommandSourceStack>.addEventCommands() {
        group("event") {
            group("debug") {
                add("story_time") {
                    if (!BCConfigs.server.events.eventDebug) {
                        it.fail("Cannot view, Event debug is off")
                        return@add 0
                    }

                    it.success("Story Event Current Time: \n\n ${StoryEvents.getTime() / 24000} day/s, ${StoryEvents.getTime()} total ticks")

                    it.success("Minecraft Day Time: \n\n ${it.source.level.dayTime / 24000} day/s, ${it.source.level.dayTime} total ticks \n")

                    val sync = it.source.level.dayTime == StoryEvents.getTime()

                    it.success("Synchronized? $sync")

                    if (!sync) {
                        it.send("reason could be player used time set command or could be older world")
                    }

                    it.send("Story Events and when they should execute (day):")

                    getEvents().forEach { time, event ->
                        if (sync) {
                            it.send("Event: ${event.eventName}, Execution Day: ${time / 24000}")
                        } else {
                            val mcTime = it.source.level.dayTime
                            val storyTime = StoryEvents.getTime()
                            val offset = mcTime - storyTime

                            val adjustedExec = time + offset
                            it.send("Event: ${event.eventName}, Adjusted Execution Day: ${adjustedExec / 24000}")
                        }

                    }

                    0
                }

                if (!PlatformUtil.isProduction()) {
                    add("sync_story_time") {
                        StoryEvents.debugSync(it.source.level)

                        0
                    }
                }
            }

            add("random") {
                val ev = EventEngine.forceExecute(it.source.playerOrException)

                if (ev != null) {
                    // Kotlin is truly amazing.
                    it.success("Triggered event ".c + ev.key.aqua + "!".c)
                } else {
                    it.success("No event triggered (picked nothing)!")
                }

                0
            }

            add(
                "force [event]", SuggestingArgument(ResourceLocationArgument.id(), EventSuggestionProvider())
            ) {
                val entity = it.source.player

                if (entity == null) {
                    it.fail("This command must only be executed by a player!")
                    return@add 0
                }

                val id = ResourceLocationArgument.getId(it, "event")
                val item = BCRegistries.EVENT.getOptional(id).getOrNull()

                if (item == null) {
                    it.fail("Could not find event with id: $id")
                    return@add 0
                }

                // Send the message before triggering it in case it throws an exception,
                // it lets players see it was triggered and *then* threw (so it can be reported to the right place)
                it.success("Triggering event ".c + id.toString().aqua + "...".c)

                item.run(entity.serverLevel(), entity, it.source.position)

                0
            }

            add("all [players]", EntityArgument.players()) {
                val players = EntityArgument.getPlayers(it, "players")

                for (player in players) {
                    for (event in BCRegistries.EVENT) {
                        event.run(player.serverLevel(), player)
                    }
                }

                it.success("Sent ALL events to ".c + players.size.toString().blue + " players.".c)

                0
            }

            add("schedule") {
                val server = it.source.server
                val overworld = server.overworld()
                val gameTime = overworld.gameTime
                val level = it.source.level

                it.success("Day ${gameTime / 24000} (gameTime $gameTime)")

                val controls = EngineControl.all().values

                if (controls.isEmpty()) {
                    it.send("No engine controllers registered.")
                    return@add 0
                }

                for (control in controls) {
                    it.send("")
                    it.send("[${control.namespace}]")

                    val eventCount = BCRegistries.EVENT.keySet().count { key -> key.namespace == control.namespace }
                    if (eventCount == 0) {
                        it.send("  No events registered — not scheduled.")
                        continue
                    }

                    val schedule = overworld.dataStorage.computeIfAbsent(
                        EventSchedule.FACTORY, EventSchedule.idFor(control.namespace)
                    )

                    val weight = control.globalEventWeight(level)
                    val perDay = control.eventFrequency(level) * Level.TICKS_PER_DAY * weight

                    it.send("  Events: $eventCount")
                    it.send("  Rate: %.3f events/day  (weight %.2f)".format(perDay, weight))
                    it.send("  Enabled here: ${control.enableEvents(level)}")

                    val last = schedule.lastFiredAt()
                    if (last == null) {
                        it.send("  Last fired: never")
                    } else {
                        val ago = gameTime - last
                        it.send("  Last fired: $ago ticks ago (%.1f min)".format(ago / 20.0 / 60.0))
                        val cooldown = EventSchedule.MIN_GAP_TICKS - ago
                        if (cooldown > 0) it.send("  Cooldown: $cooldown ticks remaining")
                    }

                    val pending = schedule.pendingSlots()
                    if (pending.isEmpty()) {
                        it.send("  No slots pending (scheduled day ${schedule.currentDay()})")
                    } else {
                        it.send("  ${pending.size} slot(s) pending:")
                        val dayStart = schedule.currentDay() * 24000L
                        pending.forEach { slot ->
                            val delta = slot - gameTime
                            val whenStr = if (delta > 0) {
                                "in $delta ticks (%.1f min)".format(delta / 20.0 / 60.0)
                            } else {
                                "DUE (${-delta} ticks ago)"
                            }
                            it.send("    %.2fh — %s".format((slot - dayStart) / 1000.0, whenStr))
                        }
                    }
                }

                0
            }

            if (!PlatformUtil.isProduction()) {
                add("reschedule") {
                    val overworld = it.source.server.overworld()
                    var count = 0

                    for (control in EngineControl.all().values) {
                        if (BCRegistries.EVENT.keySet().none { key -> key.namespace == control.namespace }) continue

                        overworld.dataStorage
                            .computeIfAbsent(EventSchedule.FACTORY, EventSchedule.idFor(control.namespace))
                            .reset()

                        count++
                    }

                    it.success("Cleared $count schedule(s) — will regenerate next tick.")
                    0
                }
            }
        }
    }
}
