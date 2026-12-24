package net.thebrokenscript.brokencore.impl.debug

import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.platform.PlatformKeyBindings
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.debug.gui.options.DebugOptionsScreen
import net.thebrokenscript.brokencore.impl.debug.gui.screen_options.DebugScreenOptionsScreen
import net.thebrokenscript.brokencore.impl.debug.util.debugEntries

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object DebugKeyHandlers {
    init {
        ClientEvents.TICK_END.on {
            while (PlatformKeyBindings.keyDebugModifier.value.consumeClick()) {
                MC.debugEntries?.toggleDebugOverlay()
            }

            while (PlatformKeyBindings.keyDebugDebugOptions.value.consumeClick()) {
                if (MC.screen is DebugScreenOptionsScreen) {
                    MC.screen = null
                } else {
                    MC.setScreen(DebugScreenOptionsScreen())
                }
            }

            while (PlatformKeyBindings.keyDebugOverlayOptions.value.consumeClick()) {
                if (MC.screen is DebugOptionsScreen) {
                    MC.screen = null
                } else {
                    MC.setScreen(DebugOptionsScreen())
                }
            }
        }
    }
}