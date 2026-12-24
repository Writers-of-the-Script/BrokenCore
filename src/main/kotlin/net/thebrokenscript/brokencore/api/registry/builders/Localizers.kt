package net.thebrokenscript.brokencore.api.registry.builders

import net.thebrokenscript.brokencore.api.registry.builders.interfaces.Localizer
import net.thebrokenscript.brokencore.api.util.LangUtil

/**
 * Functions to generate language keys for registry objects.
 */
object Localizers {
    /**
     * A simple prefixed localizer: `<prefix>.<namespace>.<path>`.
     */
    fun prefixed(prefix: String) =
        Localizer { id -> "$prefix.${id.namespace}.${id.path}" to LangUtil.getAutomaticName(id) }

    /**
     * The localizer for events.
     */
    @JvmField
    val EVENT = prefixed("event")

    /**
     * The localizer for chat responses.
     */
    @JvmField
    val CHAT_RESPONSE = prefixed("chat_response")
}
