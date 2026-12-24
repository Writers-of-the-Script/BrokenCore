package net.thebrokenscript.brokencore.impl.event.engine

import net.thebrokenscript.brokencore.api.engine.EventEngine
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.ServerEvents
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object InvalidateOnNewWorldLoad {
    init {
        ServerEvents.START.on {
            EventEngine.invalidateNamespaceCache()
        }
    }
}