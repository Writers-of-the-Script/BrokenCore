package net.thebrokenscript.brokencore.api.cutscene.nodes

import io.wispforest.owo.ui.core.Component
import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.util.Clone
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.serde.Tagged

abstract class CutsceneNode : Tagged, Clone<CutsceneNode> {
    override val tag: String get() = type.id.toString()
    abstract val type: CutsceneNodeType<*>

    /**
     * Create the UI component for this node's editor.
     */
    @SideOnly(Side.CLIENT)
    abstract fun createUI(): Component

    /**
     * Update when triggered by a change from the node-editor.
     */
    @SideOnly(Side.CLIENT)
    abstract fun liveUpdate()

    /**
     * Render this node in a cutscene.
     */
    @SideOnly(Side.CLIENT)
    abstract fun render(event: RenderEvents.LevelStageData)

    /**
     * Render this node's preview.
     */
    @SideOnly(Side.CLIENT)
    abstract fun renderPreview(event: RenderEvents.LevelStageData)

    /**
     * Apply the effects of this node.
     * This will only ever run on the client-side.
     */
    @SideOnly(Side.CLIENT)
    abstract fun applyEffects()

    /**
     * Do any setup before the cutscene starts.
     */
    @SideOnly(Side.CLIENT)
    open fun setup() {
    }

    /**
     * Do any cleanup after the cutscene ends.
     */
    @SideOnly(Side.CLIENT)
    open fun cleanup() {
    }
}
