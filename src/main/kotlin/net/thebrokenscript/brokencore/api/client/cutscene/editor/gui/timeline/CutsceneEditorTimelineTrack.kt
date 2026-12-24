package net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.timeline

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.jsonObject
import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorConstants
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractButton
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.contains
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.joml.Vector2f
import org.lwjgl.glfw.GLFW
import kotlin.math.min

class CutsceneEditorTimelineTrack(val timeline: CutsceneEditorTimeline) : AbstractButton({}) {
    private val keyframes = mutableListOf<CutsceneEditorKeyframe>()
    private var shiftPressed = false
    private var ctrlPressed = false
    fun canMove(tickRange: IntRange): Boolean {
        val other = 0..timeline.cutsceneLength
        keyframes.forEach {
            if (tickRange != it.tickRange && (tickRange !in other || tickRange in it.tickRange)) {
                return false
            }
        }
        return true
    }

    fun getKeyframeAt(tick: Int): CutsceneEditorKeyframe? {
        keyframes.forEach {
            if (tick in it.tickRange) return it
        }
        return null
    }


    fun canMoveTo(keyframe: CutsceneEditorKeyframe, time: Int, length: Int = keyframe.length): Boolean {
        val tickRange = time..<(time + length)
        keyframes.forEach {
            if (keyframe !== it) {
                val other = (it.tickRange.first - 1)..it.tickRange.last
                if (tickRange in other) {
                    return false
                }
            }
        }
        return true
    }


    init {
        callback = {
            timeline.updateSelectedLayer(this)
        }
    }

    override fun isMouseOver(mouseX: Number, mouseY: Number): Boolean {
        keyframes.forEach {
            if (it.isMouseOver(mouseX, mouseY)) return false
        }
        return super.isMouseOver(mouseX, mouseY) && !timeline.timelineCursorHovered
    }

    override fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
        return isMouseOver(mouseX.toInt(), mouseY.toInt())
    }

    private val addKeyframeButton = addChild(CutsceneEditorConstants.TEXT_PANEL_SETTINGS.create("+") {
        val keyframe = CutsceneEditorKeyframe(this)
        keyframe.length = 1
        if (canMoveTo(keyframe, timeline.cursorTime, 1) && !shiftPressed && !ctrlPressed) {
            keyframe.time = timeline.cursorTime
            keyframes.add(keyframe)
            addChild(keyframe)
            timeline.root.inspector.loadKeyframe(keyframe)
        } else if (shiftPressed && ctrlPressed) {
            timeline.root.currentKeyframe?.let {
                timeline.root.currentKeyframe = null
                removeKeyframe(it)
            }
        } else if (ctrlPressed) {
            timeline.root.currentKeyframe?.let {
                val screen = timeline.root.screen
                val freeCam = screen.freeCamera
                val cam = MC.gameRenderer.mainCamera
                val cpos = if (freeCam) screen.freeCameraPos else cam.position.toVector3f()
                val rot = if (drawSelfLast) screen.freeCameraRot else Vector2f(cam.xRot, cam.yRot)
                it.endPosition.set(cpos)
                it.endRotation = rot
                timeline.root.inspector.loadKeyframe(it)
            }
        } else if (shiftPressed) {
            timeline.root.currentKeyframe?.let {
                val screen = timeline.root.screen
                val freeCam = screen.freeCamera
                val cam = MC.gameRenderer.mainCamera
                val cpos = if (freeCam) screen.freeCameraPos else cam.position.toVector3f()
                val rot = if (drawSelfLast) screen.freeCameraRot else Vector2f(cam.xRot, cam.yRot)
                it.startPosition.set(cpos)
                it.startRotation = rot
            }

        }
    })

    fun removeKeyframe(keyframe: CutsceneEditorKeyframe) {
        keyframes.remove(keyframe)
        children.remove(keyframe)
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (keyCode == GLFW.GLFW_KEY_LEFT_SHIFT) shiftPressed = true
        if (keyCode == GLFW.GLFW_KEY_LEFT_CONTROL) ctrlPressed = true
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun keyReleased(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (keyCode == GLFW.GLFW_KEY_LEFT_SHIFT) shiftPressed = false
        if (keyCode == GLFW.GLFW_KEY_LEFT_CONTROL) ctrlPressed = false
        return super.keyReleased(keyCode, scanCode, modifiers)
    }

    override var h: Int
        get() = super.h
        set(v) {
            keyframes.forEach {
                it.h = v
            }
            super.h = v
        }

    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        CutsceneEditorConstants.COMMON_NINE_PATCH_SCALING.render(
            guiGraphics,
            BACKGROUND,
            globalX,
            globalY,
            zIndex,
            w - addKeyframeButton.w,
            h
        )
        addKeyframeButton.text =
            if (shiftPressed && !ctrlPressed) "*"
            else if (ctrlPressed && !shiftPressed) "#"
            else if (ctrlPressed) "-"
            else "+"

        if (addKeyframeButton.hovered) {
            val hoverText = if (shiftPressed && !ctrlPressed) "Set start to camera"
            else if (ctrlPressed && !shiftPressed) "Set end to camera"
            else if (ctrlPressed) "Remove keyframe"
            else "Add keyframe"
            val w = MC.font.width(hoverText)

            guiGraphics.drawString(
                MC.font,
                hoverText,
                mouseX - w - 16,
                mouseY + if (mouseY + 32 > timeline.scrollContainer.h + timeline.scrollContainer.globalY) -12 else 12,
                -1
            )
        }
        addKeyframeButton.x = w - addKeyframeButton.w
        addKeyframeButton.h = h
    }

    fun updateKeyframePosition(keyframe: CutsceneEditorKeyframe) {
        val timeDelta = keyframe.minTime.toFloat() / timeline.cutsceneLength
        val lengthDelta = min((keyframe.length.toFloat()) / timeline.cutsceneLength, 1f)
        keyframe.x = (timeDelta * (w - addKeyframeButton.w)).toInt()
        keyframe.w = (lengthDelta * (w - addKeyframeButton.w)).toInt()

    }

    fun toJson() = buildJsonArray {
        for (keyframe in keyframes) add(keyframe.toJson())
    }


    companion object {
        val BACKGROUND = BrokenCore.id("cutscene_editor/timeline_background")
        fun fromJson(json: JsonArray, timeline: CutsceneEditorTimeline): CutsceneEditorTimelineTrack {
            val track = CutsceneEditorTimelineTrack(timeline)
            for (obj in json) track.keyframes.add(CutsceneEditorKeyframe.fromJson(track, obj.jsonObject))
            return track
        }
    }

}