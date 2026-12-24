package net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.timeline

import kotlinx.serialization.json.*
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.util.FastColor
import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorConstants
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractButton
import net.thebrokenscript.brokencore.api.client.util.BezierCurve
import net.thebrokenscript.brokencore.api.cutscene.nodes.TransformNode
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.fill
import net.thebrokenscript.brokencore.api.dsl.loadJson
import net.thebrokenscript.brokencore.api.dsl.toJson
import net.thebrokenscript.brokencore.api.global.WHITE
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.joml.Vector2f

class CutsceneEditorKeyframe(var track: CutsceneEditorTimelineTrack) : AbstractButton({}) {
    internal val startPosition get() = startNode.transform.position
    internal val endPosition get() = endNode.transform.position
    internal val startNode = TransformNode()
    internal val endNode = TransformNode()
    internal var startRotation
        get() = Vector2f(startNode.transform.rotation.yaw, startNode.transform.rotation.pitch)
        set(v) {
            startNode.transform.rotation.yaw = v.x
            startNode.transform.rotation.pitch = v.y
        }
    internal var endRotation
        get() = Vector2f(endNode.transform.rotation.yaw, endNode.transform.rotation.pitch)
        set(v) {
            endNode.transform.rotation.yaw = v.x
            endNode.transform.rotation.pitch = v.y
        }
    internal val curveX = BezierCurve(
        0.0, 1.0, 1.0, 0.0, 0.1, 0.9, 0.9, 0.1
    )
    internal val curveY = BezierCurve(
        0.0, 1.0, 1.0, 0.0, 0.1, 0.9, 0.9, 0.1
    )
    internal val curveZ = BezierCurve(
        0.0, 1.0, 1.0, 0.0, 0.1, 0.9, 0.9, 0.1
    )
    internal val curveRX = BezierCurve(
        0.0, 1.0, 1.0, 0.0, 0.1, 0.9, 0.9, 0.1
    )
    internal val curveRY = BezierCurve(
        0.0, 1.0, 1.0, 0.0, 0.1, 0.9, 0.9, 0.1
    )

    init {
        callback = {
            track.timeline.root.currentKeyframe = this
        }
    }

    var minTime: Int = 0
        set(v) {
            field = v
            track.updateKeyframePosition(this)
        }
    var maxTime: Int = 1
        set(v) {
            field = v
            track.updateKeyframePosition(this)
        }
    var time
        get() = minTime
        set(v) {
            val l = length
            minTime = v
            maxTime = minTime + l
        }
    var length: Int
        get() = maxTime - minTime
        set(v) {
            maxTime = v + minTime
        }
    val tickRange; get() = minTime..maxTime
    val timeRange; get() = (minTime / 20f)..(maxTime / 20f)
    private val timeString: String
        get() {
            val seconds = track.timeline.displaySeconds
            val mi = if (seconds) timeRange.start else tickRange.first
            val mx = if (seconds) timeRange.endInclusive else tickRange.last
            return "$mi-$mx"
        }

    override fun isMouseOver(mouseX: Number, mouseY: Number): Boolean {
        return super.isMouseOver(mouseX, mouseY) && !track.timeline.timelineCursorHovered
    }

    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        if (w == 0) {
            guiGraphics.fill(globalX.toFloat(), globalY.toFloat(), globalX + 0.5f, globalY.toFloat() + h, zIndex, WHITE)
        }
        CutsceneEditorConstants.COMMON_NINE_PATCH_SCALING.render(
            guiGraphics, KEYFRAME_BG, this
        )
        if (isMouseOver(mouseX, mouseY)) {
            val scr = track.timeline.scrollContainer
            guiGraphics.disableScissor()
            guiGraphics.drawString(
                MC.font,
                timeString,
                mouseX + 4,
                mouseY - 8,
                FastColor.ARGB32.colorFromFloat(1f, 1f, 1f, 1f)
            )
            guiGraphics.enableScissor(scr.globalX, scr.globalY, scr.globalX + scr.w, scr.globalY + scr.h)
        }
    }

    fun remove() = track.removeKeyframe(this)

    fun toJson() = buildJsonObject {
        put("start_position", startPosition.toJson())
        put("end_position", endPosition.toJson())
        put("start_rotation", startRotation.toJson())
        put("end_rotation", endRotation.toJson())
        put("curveX", curveX.toJson())
        put("curveY", curveY.toJson())
        put("curveZ", curveZ.toJson())
        put("curveRX", curveZ.toJson())
        put("curveRY", curveZ.toJson())
        put("time", time)
        put("length", length)
    }

    fun loadJson(jsonObject: JsonObject): CutsceneEditorKeyframe {
        startPosition.loadJson(jsonObject["start_position"]!!.jsonArray)
        endPosition.loadJson(jsonObject["end_position"]!!.jsonArray)
        startRotation = Vector2f().loadJson(jsonObject["start_rotation"]!!.jsonArray)
        endRotation = Vector2f().loadJson(jsonObject["end_rotation"]!!.jsonArray)
        curveX.loadJson(jsonObject["curveX"]!!.jsonArray)
        curveY.loadJson(jsonObject["curveY"]!!.jsonArray)
        curveZ.loadJson(jsonObject["curveZ"]!!.jsonArray)
        curveRX.loadJson(jsonObject["curveRX"]!!.jsonArray)
        curveRY.loadJson(jsonObject["curveRX"]!!.jsonArray)
        length = jsonObject["length"]!!.jsonPrimitive.int
        time = jsonObject["time"]!!.jsonPrimitive.int
        return this
    }

    companion object {
        val KEYFRAME_BG = BrokenCore.id("cutscene_editor/keyframe_background")
        val KEYFRAME = BrokenCore.id("cutscene_editor/keyframe")
        fun fromJson(track: CutsceneEditorTimelineTrack, jsonObject: JsonObject) =
            CutsceneEditorKeyframe(track).loadJson(jsonObject)
    }

}