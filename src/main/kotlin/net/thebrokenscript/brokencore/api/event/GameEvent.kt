package net.thebrokenscript.brokencore.api.event

import java.util.*
import java.util.function.Consumer

/**
 * A global event.
 *
 * This is a nicer alternative to writing mixins for everything where
 * instead, callbacks are submitted to the event's listener list, and
 * a single mixin can handle execution.
 *
 * Callbacks are in the form of [Consumer]s, where they accept the data
 * [D], which is the type of the data the event has.
 *
 * [GameEvent]s can be subscribed to using the [on] method, and can be
 * triggered using the [call] method for events that cannot be canceled,
 * and using the [callCancelable] for events that ***can*** be canceled.
 *
 * ### Cancelable
 *
 * If the event's data ([D]) implements [Cancelable], the data will have
 * a field ([Cancelable.canceled]), which determines whether the game's
 * regular process when the event is fired will run.
 *
 * More information can be found in the [Cancelable] class.
 */
open class GameEvent<D> {
    internal val listeners: MutableMap<UUID, Consumer<D>> =
        Collections.synchronizedMap(LinkedHashMap())

    internal fun snapshot(): List<Consumer<D>> = synchronized(listeners) { listeners.values.toList() }

    companion object {
        // We don't have a "Self" type, soo.....
        // TODO: Why aren't these regular methods?

        @JvmStatic
        fun <D, T : GameEvent<D>> T.on(handler: D.() -> Unit) = EventListener(UUID.randomUUID(), this).also {
            listeners[it.uuid] = Consumer(handler)
        }

        @JvmStatic
        fun <D, T : GameEvent<D>> T.call(data: D) = snapshot().forEach { it.accept(data) }

        @JvmStatic
        fun <D : Cancelable, T : GameEvent<D>> T.callCancelable(data: D): Boolean {
            val funcs = snapshot().iterator()

            while (!data.canceled && funcs.hasNext()) {
                funcs.next().accept(data)
            }

            return data.canceled
        }
    }
}
