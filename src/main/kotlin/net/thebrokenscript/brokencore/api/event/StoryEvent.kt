package net.thebrokenscript.brokencore.api.event

import net.minecraft.server.MinecraftServer
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue

/**
 * A story event.
 *
 * These events will be called at each time specified in the [times] array, where each
 * element is a number of ticks since the start of the world.
 *
 * Ticks are, however, counted internally - they are not based on the game's time. Instead,
 * they will be tracked with a custom handler. If there are no players online, then it will
 * not track ticks.
 *
 * Screw you, people who manipulate the in-game time to farm content. It ain't gonna work here.
 */
abstract class StoryEvent(vararg val times: Number) {
    private lateinit var server: MinecraftServer

    val eventName: String get() = this::class.simpleName ?: "UnknownEvent"

    /**
     * Whether the event can execute.
     *
     * This is for extra prerequisites that prevent the event from being triggered.
     *
     * If this returns false when the event is supposed to be executed, the event will be
     * skipped, and will not be called again until the tick counter reaches another point
     * in the [times] array.
     *
     * Since this is a story event, the full Minecraft server object is provided,
     * not just a single level or player. This will only ever run on the server-side.
     */
    open fun canExecute(server: MinecraftServer): Boolean = true

    /**
     * Called when the event is executed.
     *
     * This will only ever be called if the event's [canExecute] function returns
     * true, and the time tracker hits one of the event's [times].
     *
     * Since this is a story event, the full Minecraft server object is provided,
     * not just a single level or player. This will only ever run on the server-side.
     */
    protected abstract fun execute(server: MinecraftServer)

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
    fun run(server: MinecraftServer) {
        this.server = server

        execute(server)
    }

    /**
     * Queue a task to run after the provided number of server ticks.
     *
     * The given [action] will be submitted to the server's global
     * [net.thebrokenscript.brokencore.api.queue.WorkQueue].
     */
    protected fun queue(afterTicks: Long, action: () -> Unit) {
        server.queue.add(afterTicks) {
            action()
        }
    }
}
