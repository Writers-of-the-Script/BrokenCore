package net.thebrokenscript.brokencore.api.client.cutscene

import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.cutscene.Cutscene
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import java.util.*

@SideOnly(Side.CLIENT)
@ForceRuntimeInit
object CutsceneHandler {
    val loaded = mutableMapOf<UUID, Cutscene>()

    // TODO: add PortalRenderer.isRenderingPortal() to this renderEvent, for additional performance of the portals

    init {
        RenderEvents.LEVEL_STAGE.on {
            loaded.values.forEach { it.render(this, partialTick.gameTimeDeltaTicks / 10f) }
        }
    }

    fun play(cutscene: Cutscene) {
        loaded[cutscene.uuid] = cutscene
        cutscene.play()
    }

    fun stop(cutscene: UUID) {
        loaded.remove(cutscene)?.stop()
    }
}