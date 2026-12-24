package net.thebrokenscript.brokencore.api.responses

import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.dsl.clean
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue
import net.thebrokenscript.brokencore.impl.config.BCConfigs

/**
 * A chat response.
 *
 * Chat responses are triggered by players typing certain trigger phrases
 * in the in-game chat. The detection behavior (case sensitivity, includes
 * versus equals, punctuation, etc.) can be configured by overriding any
 * of their respective getters in this class.
 *
 * The handler responsible for triggering chat responses is always registered
 * with the highest priority, to enable compatibility with mods that modify
 * the chat system.
 *
 * Only one instance of any of this class's implementors will ever exist, that
 * being the instance added to the chat response registry. Use caution when
 * storing state in fields, as the context (triggering players and levels)
 * can change on a whim.
 *
 * Chat responses will only ever be executed server-side, hence the usage of
 * [ServerLevel] and [ServerPlayer] as opposed to their common counterparts.
 */
abstract class ChatResponse {
    private lateinit var level: ServerLevel
    private lateinit var sender: ServerPlayer

    protected var lastResponseTime: Long = 0

    /**
     * The delay in ticks before calling the `respond()` function.
     * This defaults to 0 ticks, executing the response's [respond] function immediately.
     *
     * Note that the delay might be ignored based on the config [forceFastResponses][net.thebrokenscript.brokencore.impl.config.ChatConfig.forceFastResponses].
     */
    open val delay get() = 0L

    /**
     * Whether the matches check should be case-sensitive.
     * This defaults to `false`, meaning the system will ignore capitalization in triggers.
     */
    open val caseSensitive get() = false

    /**
     * Require the player's full message to match one of the registered triggers.
     * This defaults to `false`, meaning the system will check for any of the triggers
     * anywhere inside the players' messages, instead of checking for the players'
     * messages matching any of the triggers exactly (which is how this behaves when it
     * returns `true`).
     */
    open val isFullMessage get() = false

    /**
     * Whether to ignore punctuation in messages.
     * This defaults to `true`, meaning the system will strip all punctuation from users'
     * messages as well as triggers before checking for matches.
     */
    open val ignorePunctuation get() = true
    /**
     * A list of strings that trigger this response.
     * These are used to detect a match with this response. If a user's message matches
     * any of these triggers (respecting the criteria defined in this class), the system
     * will run the [respond] function after the specified [delay].
     */
    abstract val triggers: List<String>

    /**
     * A list of regex expressions that trigger this response.
     * functions identically to string triggers, are checked after string triggers, and do not use [isFullMessage],
     * [ignorePunctuation], and [caseSensitive].
     * If a boolean in a pair is `true` the regex will require a full match, otherwise it will
     * require a match to be contained within a message
     */
    open val regexTriggers: List<Pair<Boolean, Regex>> = emptyList()

    /**
     * Check if this response matches the message based on the conditions.
     */
    open fun check(message: String): Boolean {
        val msg = if (ignorePunctuation) message.clean else message
        val triggers = if (ignorePunctuation) triggers.map(String::clean) else triggers
        val cond = if (isFullMessage) {
            if (caseSensitive) triggers.contains(msg) else triggers.map { it.lowercase() }.contains(msg.lowercase())
        } else {
            if (caseSensitive) triggers.any { msg.contains(it) } else triggers
                .map { it.lowercase() }
                .any { msg.lowercase().contains(it) }
        }
        if (cond) return true
        else for ((needsFullMatch, regex) in regexTriggers) if (
            if (needsFullMatch) regex.matches(message)
            else regex.containsMatchIn(message)
        ) return true
        return false
    }

    /**
     * Get the delay for a message to be responded to.
     *
     * This is an alternative to modifying the basic [delay] getter, allowing for more
     * complex context-based calculations for the delay (level data, other variables, etc.).
     *
     * If you need more custom logic for delay times than a constant, override this.
     * Otherwise, stick to overriding [delay] (it's cleaner).
     *
     * Note that the delay might be ignored based on the config [net.thebrokenscript.brokencore.impl.config.ChatConfig.forceFastResponses].
     */
    protected open fun getDelay(level: ServerLevel, sender: ServerPlayer) = delay

    /**
     * Called when the chat response is triggered.
     *
     * This will only ever run server-side. The given [level] is the same as the level
     * the [sender] was in at the time of the message being sent.
     */
    protected open fun respond(level: ServerLevel, sender: ServerPlayer) {
        lastResponseTime = level.gameTime
    }

    /**
     * Conditions that need to be met for Chat Response to be executed
     */
    open fun shouldExecute(level: ServerLevel, sender: ServerPlayer) : Boolean = true

    /**
     * Call the chat response (internal).
     *
     * This will set up any required extra state for the [respond] method, call the [respond]
     * method, and perform any necessary cleanup after responding.
     *
     * This function is responsible for queueing the [respond] call based on the delay.
     */
    fun execute(level: ServerLevel, sender: ServerPlayer) {

        level.server.queue.add(if (BCConfigs.server.chat.forceFastResponses) 1 else getDelay(level, sender)) {
            this.level = level
            this.sender = sender

            respond(level, sender)
        }

    }

    /**
     * Queue a task to execute after the provided number of server ticks.
     *
     * The given [action] will be submitted to the server's global
     * [net.thebrokenscript.brokencore.api.queue.WorkQueue].
     */
    protected fun afterTicks(afterTicks: Long, action: () -> Unit) {
        level.server.queue.add(afterTicks) {
            action()
        }
    }
}
