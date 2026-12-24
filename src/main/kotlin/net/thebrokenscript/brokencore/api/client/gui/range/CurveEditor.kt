package net.thebrokenscript.brokencore.api.client.gui.range

import kotlinx.serialization.json.*
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractNodePreset
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import net.thebrokenscript.brokencore.api.client.util.BezierCurve
import net.thebrokenscript.brokencore.api.dsl.line
import net.thebrokenscript.brokencore.api.global.clamp
import org.joml.Vector2d
import org.joml.Vector2i

class CurveEditor(
    private val bgTexture: ResourceLocation,
    private val bgScaling: SpriteScalingSettings,
    @Volatile var curve: BezierCurve = BezierCurve(
        0.0, 1.0, 1.0, 0.0, 0.1, 0.9, 0.9, 0.1
    )
) : AbstractGuiNode2D(), GuiEventListener {
    override fun getRectangle() = super<AbstractGuiNode2D>.getRectangle()

    private var clickX = 0.0
    private var clickY = 0.0
    private var ctrlState = 0

    fun interpolate(delta: Float) = curve.getPoint(delta).x
    fun interpolate(delta: Double) = curve.getPoint(delta).x

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        updateCtrlState(mouseX, mouseY, button == 0)
        clickX = mouseX
        clickY = mouseY
        return true
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        updateCtrlState(mouseX, mouseY, false)
        return true
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        if (((ctrlState ushr 2) and 0b10) == 0 && (ctrlState and 0b10) == 0) updateCtrlState(mouseX, mouseY, false)
        if (((ctrlState ushr 2) and 0b10) != 0) curve.ctrlA = scaleMouseCoords(mouseX, mouseY)
        if ((ctrlState and 0b10) != 0) curve.ctrlB = scaleMouseCoords(mouseX, mouseY)
    }

    private fun scaleMouseCoords(mouseX: Double, mouseY: Double) =
        Vector2d(
            Math.clamp(
                (mouseX - globalX),
                bgScaling.ninePatchSettings.l.toDouble(),
                w.toDouble() - bgScaling.ninePatchSettings.r
            ) / w,
            Math.clamp(
                (mouseY - globalY),
                bgScaling.ninePatchSettings.t.toDouble(),
                h.toDouble() - bgScaling.ninePatchSettings.b
            ) / h
        )

    private fun scaleCtrlCoords(x: Double, y: Double) =
        Vector2i(
            (x * w + globalX).toInt(),
            (y * h + globalY).toInt()
        )

    private fun updateCtrlState(mouseX: Double, mouseY: Double, clicking: Boolean) {
        // probably more complex than it needed to be, but I wanted to do it like this, so I did
        val hovering = isMouseOver(mouseX.toInt(), mouseY.toInt())
        val a = scaleCtrlCoords(curve.ctrlAX, curve.ctrlAY)
        val b = scaleCtrlCoords(curve.ctrlBX, curve.ctrlBY)
        val x = mouseX.toInt()
        val y = mouseY.toInt()
        val aState = (if (
            x in ((a.x - CTRL_SIZE)..(a.x + CTRL_SIZE)) &&
            y in ((a.y - CTRL_SIZE)..(a.y + CTRL_SIZE)) && hovering
        ) {
            if (clicking) 0b10
            else 0b01
        } else 0b00) shl 2
        if (aState != 0) {
            ctrlState = aState
            return
        }
        val bState = if (
            x in ((b.x - CTRL_SIZE)..(b.x + CTRL_SIZE)) &&
            y in ((b.y - CTRL_SIZE)..(b.y + CTRL_SIZE)) && hovering
        ) {
            if (clicking) 0b10
            else 0b01
        } else 0b00

        ctrlState = bState
    }

    private fun getCtrlCol(endPoint: Boolean): Int {
        val state = if (endPoint) ctrlState else ctrlState ushr 2
        return if (state and 0b10 != 0) CTRL_PRESSED_COL
        else if (state and 0b01 != 0) CTRL_HOVERED_COL
        else CTRL_NORMAL_COL
    }

    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        val ctrlA = scaleCtrlCoords(curve.ctrlAX, curve.ctrlAY)
        val ctrlB = scaleCtrlCoords(curve.ctrlBX, curve.ctrlBY)
        val l = bgScaling.ninePatchSettings.l
        val t = bgScaling.ninePatchSettings.t
        val r = bgScaling.ninePatchSettings.r
        val b = bgScaling.ninePatchSettings.b
        val colorA = getCtrlCol(false)
        val colorB = getCtrlCol(true)
        val redA = FastColor.ARGB32.red(colorA).toFloat() / 255f
        val greenA = FastColor.ARGB32.green(colorA).toFloat() / 255f
        val blueA = FastColor.ARGB32.blue(colorA).toFloat() / 255f
        val redB = FastColor.ARGB32.red(colorB).toFloat() / 255
        val greenB = FastColor.ARGB32.green(colorB).toFloat() / 255
        val blueB = FastColor.ARGB32.blue(colorB).toFloat() / 255
        bgScaling.render(guiGraphics, bgTexture, this)
        bgScaling.clip(guiGraphics, this) {
            guiGraphics.line(
                ctrlA.x.toFloat(),
                ctrlA.y.toFloat(),
                globalX.toFloat() + l,
                globalY.toFloat() + h - t,
                zIndex,
                1f,
                redA,
                greenA,
                blueA,
                1f
            )
            guiGraphics.line(
                ctrlB.x.toFloat(),
                ctrlB.y.toFloat(),
                globalX.toFloat() + w - r,
                globalY.toFloat() + b,
                zIndex,
                1f,
                redB,
                greenB,
                blueB,
                1f
            )
            curve.render(
                guiGraphics,
                globalX + l,
                globalY + t,
                w clamp 8..32,
                Vector2d(w.toDouble() - (l + r), h.toDouble() - (b + t)),
                zIndex,
                2f
            )
            guiGraphics.fill(
                ctrlB.x - CTRL_SIZE,
                ctrlB.y - CTRL_SIZE,
                ctrlB.x + CTRL_SIZE,
                ctrlB.y + CTRL_SIZE,
                zIndex,
                colorB
            )
            guiGraphics.fill(
                ctrlA.x - CTRL_SIZE,
                ctrlA.y - CTRL_SIZE,
                ctrlA.x + CTRL_SIZE,
                ctrlA.y + CTRL_SIZE,
                zIndex,
                colorA
            )
        }
    }

    override fun setFocused(focused: Boolean) {}
    override fun isFocused() = false

    companion object {
        private const val CTRL_SIZE = 2
        private const val CTRL_NORMAL_COL = -1
        private const val CTRL_HOVERED_COL = -8421505
        private const val CTRL_PRESSED_COL = -10197916
    }

    class CurvePreset : AbstractNodePreset<CurveEditor>() {
        override fun load(node: CurveEditor, jsonObject: JsonObject) {
            val a = jsonObject["a"]!!.jsonArray
            val b = jsonObject["b"]!!.jsonArray
            node.curve.ctrlA = Vector2d(a[0].jsonPrimitive.double, a[1].jsonPrimitive.double)
            node.curve.ctrlB = Vector2d(b[0].jsonPrimitive.double, b[1].jsonPrimitive.double)
        }

        override fun save(node: CurveEditor): JsonObject {
            return buildJsonObject {
                put("a", buildJsonArray {
                    add(node.curve.ctrlAX)
                    add(node.curve.ctrlAY)
                })
                put("b", buildJsonArray {
                    add(node.curve.ctrlBX)
                    add(node.curve.ctrlBY)
                })
            }
        }

    }
}