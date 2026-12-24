package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.client.gui.screens.Screen
import net.thebrokenscript.brokencore.api.event.Cancelable
import net.thebrokenscript.brokencore.api.event.GameEvent

object ClientEvents {
    @JvmField
    val TICK_END = GameEvent<Data>()

    @JvmField
    val INACTIVE_TICK_END = GameEvent<Data>()

    @JvmField
    val STARTUP = GameEvent<Data>()

    @JvmField
    val EARLY_STARTUP = GameEvent<Data>()

    @JvmField
    val CINEMATIC_BODY_VISIBILITY = GameEvent<BodyVisibility>()

    @JvmField
    val SHUTDOWN = GameEvent<Data>()

    @JvmField
    val OPEN_SCREEN = GameEvent<OpenScreen>()

    open class Data

    open class OpenScreen @JvmOverloads constructor(
        var screen: Screen?, override var canceled: Boolean = false
    ) : Cancelable

    class BodyVisibility(val visible: Boolean) : Data()
}
