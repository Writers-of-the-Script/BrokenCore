package net.thebrokenscript.brokencore.impl.handlers

import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorScreen
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.platform.PlatformKeyBindings
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object KeyHandlers {
    init {
        ClientEvents.TICK_END.on {
            while (PlatformKeyBindings.openCutsceneEditor.value.consumeClick()) {
                if (MC.screen is CutsceneEditorScreen) {
                    MC.screen = null
                } else {
                    MC.setScreen(CutsceneEditorScreen())
                }
            }
        }
    }
}