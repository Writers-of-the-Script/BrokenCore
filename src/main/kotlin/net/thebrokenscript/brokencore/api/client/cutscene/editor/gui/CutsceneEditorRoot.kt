package net.thebrokenscript.brokencore.api.client.cutscene.editor.gui

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorScreen
import net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.inspector.CutsceneEditorInspector
import net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.timeline.CutsceneEditorKeyframe
import net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.timeline.CutsceneEditorTimeline
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.directionalTriangle
import net.thebrokenscript.brokencore.api.dsl.line
import net.thebrokenscript.brokencore.api.dsl.miximpl.overrides
import net.thebrokenscript.brokencore.api.dsl.toFloat
import net.thebrokenscript.brokencore.api.global.toRadians
import net.thebrokenscript.brokencore.api.render.CensorQuad
import net.thebrokenscript.brokencore.api.util.math.lerpf
import org.joml.Vector2f
import org.joml.Vector3f

class CutsceneEditorRoot(val screen: CutsceneEditorScreen) : AbstractGuiNode2D() {
    val cutsceneLength get() = timeline.cutsceneLength
    internal val timeline = addChild(CutsceneEditorTimeline(this))
    internal val inspector = addChild(CutsceneEditorInspector(this))
    var currentKeyframe: CutsceneEditorKeyframe? = null
        set(v) {
            field = v
            if (v != null) inspector.loadKeyframe(v)
        }

    init {
        updateElements()
    }


    override var w: Int
        get() = super.w
        set(_) {
            updateElements()
        }
    override var h: Int
        get() = super.h
        set(_) {
            updateElements()
        }

    private fun updateElements() {
        x = 0
        y = 0
        super.w = MC.window.guiScaledWidth
        super.h = MC.window.guiScaledHeight
        val timelineY = (MC.window.guiScaledHeight * 0.75).toInt()
        val timelineHeight = MC.window.guiScaledHeight - timelineY
        timeline.w = w
        timeline.y = timelineY
        timeline.h = timelineHeight
        val inspectorWidth = (MC.window.guiScaledWidth * 0.273).toInt()
        inspector.x = MC.window.guiScaledWidth - inspectorWidth
        inspector.h = (MC.window.guiScaledHeight * 0.75).toInt()
        inspector.w = inspectorWidth
    }

    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        currentKeyframe?.track?.let { track ->
            val cpos = MC.gameRenderer.mainCamera.position.toVector3f()
            val cOfs = if (MC.gameRenderer.mainCamera.overrides.active) Vector3f(screen.freeCameraPos).sub(MC.player!!.eyePosition.toVector3f()) else Vector3f(0f)
            repeat(cutsceneLength) {
                track.getKeyframeAt(it)?.let { keyframe ->
                    if (it + 1 < cutsceneLength && it + 1 < keyframe.maxTime + 1) {
                        val deltaX = keyframe.curveX.getPoint((it - keyframe.time) / keyframe.length.toFloat()).toFloat().x
                        val nextDeltaX = keyframe.curveX.getPoint(((it + 1) - keyframe.time) / keyframe.length.toFloat()).toFloat().x
                        val deltaY = keyframe.curveY.getPoint((it - keyframe.time) / keyframe.length.toFloat()).toFloat().x
                        val nextDeltaY = keyframe.curveY.getPoint(((it + 1) - keyframe.time) / keyframe.length.toFloat()).toFloat().x
                        val deltaZ = keyframe.curveZ.getPoint((it - keyframe.time) / keyframe.length.toFloat()).toFloat().x
                        val nextDeltaZ = keyframe.curveZ.getPoint(((it + 1) - keyframe.time) / keyframe.length.toFloat()).toFloat().x
                        val pos = Vector3f(
                            lerpf(deltaX, keyframe.startPosition.x, keyframe.endPosition.x),
                            lerpf(deltaY, keyframe.startPosition.y, keyframe.endPosition.y),
                            lerpf(deltaZ, keyframe.startPosition.z, keyframe.endPosition.z),
                        )
                        val nextPos = Vector3f(
                            lerpf(nextDeltaX, keyframe.startPosition.x, keyframe.endPosition.x),
                            lerpf(nextDeltaY, keyframe.startPosition.y, keyframe.endPosition.y),
                            lerpf(nextDeltaZ, keyframe.startPosition.z, keyframe.endPosition.z),
                        )
                        val rot = Vector2f(
                            lerpf(deltaX, keyframe.startRotation.x, keyframe.endRotation.x),
                            lerpf(deltaY, keyframe.startRotation.y, keyframe.endRotation.y),
                        )
                        val rPos = Vector3f(pos).add(Vector3f(0f,0f,0.5f)
                            .rotateX(-rot.x.toRadians)
                            .rotateY(-rot.y.toRadians)
                        )
                        val s = CensorQuad.projectPositionToScreen(Vector3f(pos).sub(cOfs))
                        val e = CensorQuad.projectPositionToScreen(Vector3f(nextPos).sub(cOfs))
                        val rs = CensorQuad.projectPositionToScreen(Vector3f(rPos).sub(cOfs))
                        val d = 5f
                        if (s.z < 1 && e.z < 1) guiGraphics.line(s.x, s.y, e.x, e.y , -2, d, 1f, 0f,0f, 1f)
                        if (rs.z < 1 && s.z < 1) guiGraphics.directionalTriangle(s.x, s.y, rs.x, rs.y, -1, d, 0f,0f,1f, 1f)
                    }
                }
            }
        }
    }



}