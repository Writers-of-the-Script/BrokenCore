package net.thebrokenscript.brokencore.api.event

/**
 * A marker for whether a [GameEvent] can be canceled.
 *
 * The data for a [GameEvent] must implement this interface if it
 * can be canceled.
 *
 * If the field [canceled] is set to `true` by any of the event's
 * listeners, the event system will immediately stop executing any
 * following listeners, as well as potentially cancel any action
 * that would normally follow the event being fired.
 */
interface Cancelable {
    /**
     * Whether the event should be canceled.
     *
     * Setting this to `true` will immediately stop execution of any of the
     * remaining listeners subscribed to the event (meaning that whatever sets
     * this to `true` will be the last listener to execute), and potentially
     * cancel any action that would normally happen afterward. (However, this is
     * up to user implementation, but it is a common way of doing things.)
     */
    var canceled: Boolean
}
