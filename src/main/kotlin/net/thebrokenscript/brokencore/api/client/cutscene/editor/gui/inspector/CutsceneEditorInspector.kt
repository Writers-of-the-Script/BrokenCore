package net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.inspector

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorConstants
import net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.CutsceneEditorRoot
import net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.timeline.CutsceneEditorKeyframe
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.container.VListContainer
import net.thebrokenscript.brokencore.api.client.gui.field.Vector2Field
import net.thebrokenscript.brokencore.api.client.gui.field.Vector3Field
import net.thebrokenscript.brokencore.api.client.gui.settings.LabelSettings


class CutsceneEditorInspector(val root: CutsceneEditorRoot) : AbstractGuiNode2D() {
    private val currentKeyframe get() = root.currentKeyframe
    private val scrollContainer = addChild(CutsceneEditorConstants.createScrollContainer())
    private val list = scrollContainer.addChild((VListContainer()))
    val cutsceneLength get() = root.cutsceneLength
    init {
        val label = list.addChild(LabelSettings.DEFAULT.create("Time"))
        label.h = 8
    }
    private val timeField = list.addChild(CutsceneEditorConstants.createIntField())
    init {
        val label = list.addChild(LabelSettings.DEFAULT.create("Length"))
        label.h = 8
    }
    private val lengthField = list.addChild(CutsceneEditorConstants.createIntField())
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("Start Position"))
        field.h = 8
    }
    private val startPosField = list.addChild(Vector3Field(CutsceneEditorConstants.TEXT_BOX, CutsceneEditorConstants.COMMON_NINE_PATCH_SCALING))
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("Start Rotation"))
        field.h = 8
    }
    private val startRotField = list.addChild(Vector2Field(CutsceneEditorConstants.TEXT_BOX, CutsceneEditorConstants.COMMON_NINE_PATCH_SCALING))

    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("End Position"))
        field.h = 8
    }
    private val endPosField = list.addChild(Vector3Field(CutsceneEditorConstants.TEXT_BOX, CutsceneEditorConstants.COMMON_NINE_PATCH_SCALING))
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("End Rotation"))
        field.h = 8
    }
    private val endRotField = list.addChild(Vector2Field(CutsceneEditorConstants.TEXT_BOX, CutsceneEditorConstants.COMMON_NINE_PATCH_SCALING))

    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("Transition"))
        field.h = 8
    }
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("X Curve"))
        field.h = 8
    }
    val transitionCurveX = list.addChild(CutsceneEditorConstants.createCurveEditor())
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("Y Curve"))
        field.h = 8
    }
    val transitionCurveY = list.addChild(CutsceneEditorConstants.createCurveEditor())
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("Z Curve"))
        field.h = 8
    }
    val transitionCurveZ = list.addChild(CutsceneEditorConstants.createCurveEditor())
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("X Rotation Curve"))
        field.h = 8
    }
    val transitionCurveRX = list.addChild(CutsceneEditorConstants.createCurveEditor())
    init {
        val field = list.addChild(LabelSettings.DEFAULT.create("Y Rotation Curve"))
        field.h = 8
    }
    val transitionCurveRY = list.addChild(CutsceneEditorConstants.createCurveEditor())


    override var w: Int
        get() = super.w
        set(v) {
            super.w = w
            transitionCurveX.h = v
            transitionCurveY.h = v
            transitionCurveZ.h = v
            transitionCurveRX.h = v
            transitionCurveRY.h = v
            scrollContainer.w = v
            list.w = v - 8
        }
    override var h: Int
        get() = super.h
        set(v) {
            super.h = h
            scrollContainer.h = v
            list.h = v
        }
    init {
        lengthField.changeCallback = {
            val keyframe = currentKeyframe
            if (keyframe != null) {
                val time = keyframe.time
                val length = lengthField.intValue
                val canMove = keyframe.track.canMoveTo(keyframe, time, length)
                if (time + length > cutsceneLength && canMove) {
                    val newLength = cutsceneLength - time
                    keyframe.length = newLength
                    lengthField.intValue = newLength
                } else if (length < 1 && canMove) {
                    keyframe.length = 1
                    lengthField.intValue = 1
                } else if (canMove) keyframe.length = length
            }
        }
        timeField.changeCallback = {
            val keyframe = currentKeyframe
            if (keyframe != null) {
                val time = timeField.intValue
                val length = keyframe.length
                val canMove = keyframe.track.canMoveTo(keyframe, time)
                if (time + length > cutsceneLength && canMove) {
                    val newTime = cutsceneLength - length
                    keyframe.time = newTime
                    timeField.intValue = newTime
                } else if (time < 0 && canMove) {
                    keyframe.time = 0
                    timeField.intValue = 0
                } else if (canMove) keyframe.time = time
            }
        }
        endPosField.changeCallback = { _, _, _ ->
            currentKeyframe?.startPosition?.set(startPosField.doubleValue)
        }
        startPosField.changeCallback = { _, _, _ ->
            currentKeyframe?.startPosition?.set(startPosField.doubleValue)
        }
        timeField.unfocusedCallback = {
            val keyframe = currentKeyframe
            if (keyframe != null) timeField.intValue = keyframe.time
        }
        lengthField.unfocusedCallback = {
            val keyframe = currentKeyframe
            if (keyframe != null) lengthField.intValue = keyframe.length
        }
        startPosField.changeCallback = {_,_,_->currentKeyframe?.startPosition?.set(startPosField.doubleValue)}
        endPosField.changeCallback = {_,_,_->currentKeyframe?.endPosition?.set(endPosField.doubleValue)}
        startRotField.changeCallback = {_,_->
            val keyframe = currentKeyframe
            if (keyframe != null) keyframe.startRotation = startRotField.floatValue
        }
        endRotField.changeCallback = {_,_->
            val keyframe = currentKeyframe
            if (keyframe != null) keyframe.endRotation = endRotField.floatValue
        }
        list.updateChildren()
    }




    fun loadKeyframe(keyframe: CutsceneEditorKeyframe) {
        lengthField.intValue = keyframe.length
        timeField.intValue = keyframe.minTime
        startPosField.floatValue = keyframe.startPosition
        endPosField.floatValue = keyframe.endPosition
        startRotField.floatValue = keyframe.startRotation
        endRotField.floatValue = keyframe.endRotation
        transitionCurveX.curve = keyframe.curveX
        transitionCurveY.curve = keyframe.curveY
        transitionCurveZ.curve = keyframe.curveZ
        transitionCurveRX.curve = keyframe.curveRX
        transitionCurveRY.curve = keyframe.curveRY
    }


    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        CutsceneEditorConstants.COMMON_NINE_PATCH_SCALING.render(guiGraphics, CutsceneEditorConstants.GENERIC_BACKGROUND, scrollContainer)
    }
}