package net.thebrokenscript.brokencore.api.event

import java.io.Closeable
import java.util.*

class EventListener(val uuid: UUID, val event: GameEvent<*>) : Closeable {
    fun detach() {
        event.listeners.remove(uuid)
    }

    override fun close() {
        detach()
    }
}