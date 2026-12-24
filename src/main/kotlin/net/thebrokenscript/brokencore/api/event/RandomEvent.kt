package net.thebrokenscript.brokencore.api.event

import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue

/**
 * A random event.
 *
 * When registered to the random events registry, there will be a chance every tick
 * for this event to be called.
 *
 * Only one instance of any inheriting classes will ever exist, so use caution when
 * storing local state. It's usually better to use data attachments or level data.
 *
 * The context for a random event will always be a [ServerLevel] and a [ServerPlayer].
 * The [ServerPlayer] will be chosen randomly from the list of players online when
 * the event is executed, and the [ServerLevel] is simply the level that player is in.
 *
 * These events will only ever run server-side, and never client-side.
 */
abstract class RandomEvent(val weight: Float) {
    private lateinit var level: ServerLevel
    private lateinit var player: ServerPlayer

    constructor(weight: Number) : this(weight.toFloat())

    /**
     * Whether the event is able to execute.
     *
     * This method is called each time events are supposed to execute, regardless
     * of whether this one was chosen or not. The result of this is then used to
     * build a list of which events can be called at the current random event tick,
     * and it will pick one from there to execute.
     *
     * Random event ticks are, well, random, and are based on chance throughout the
     * game. Even so, it's best to keep this function's body as light and optimized
     * as possible to mitigate any potential performance issues.
     *
     * Defaults to `true`, however can be overridden by the implementor.
     *
     * If this returns `false`, the event will not be added to the random
     * selection pool for the given random event tick.
     */
    open fun canExecute(level: ServerLevel, player: ServerPlayer, pos: Vec3 = player.position()): Boolean = true

    /**
     * Called when the event is executed.
     *
     * This will only ever be called if the event's [canExecute] function returns
     * true **and** the [net.thebrokenscript.brokencore.api.engine.EventEngine]
     * picks this event to execute on a given random event tick.
     *
     * The [pos] parameter is simply the position of the [player] when the event
     * is executed.
     *
     * The [player] is picked randomly from the list of players on the server.
     */
    protected abstract fun execute(level: ServerLevel, player: ServerPlayer, pos: Vec3 = player.position())

    /**
     * Executes the event.
     *
     * This will save any extra state needed before execution, call the [execute]
     * function, and then run any necessary cleanup after the event's execution.
     *
     * This is what the event engine uses to execute events and should be the
     * only user-facing API needed to call events.
     *
     * Don't try running [execute] directly, it could break things. We see you,
     * reflection users. You can't hide from us. <o>
     */
    fun run(level: ServerLevel, player: ServerPlayer, pos: Vec3 = player.position()) {
        this.level = level
        this.player = player

        execute(level, player, pos)
    }

    /**
     * Queue a task to run after the provided number of server ticks.
     *
     * The given [action] will be submitted to the server's global
     * [net.thebrokenscript.brokencore.api.queue.WorkQueue].
     */
    protected fun queue(afterTicks: Long, action: () -> Unit) {
        level.server.queue.add(afterTicks) {
            action()
        }
    }
}