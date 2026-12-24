package net.thebrokenscript.brokencore.api.client.cutscene

import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object EditorRenderer {
    init {

        // TODO: add PortalRenderer.isRenderingPortal() to this renderEvent, for additional performance of the portals

        RenderEvents.LEVEL_STAGE.on {
            val cur = EditorContext.activeCutscene ?: return@on

            if (cur.playing) return@on

            for (track in cur.tracks) {
                for (node in track.nodes.values) {
                    node.renderPreview(this)
                }
            }
        }
    }
}
