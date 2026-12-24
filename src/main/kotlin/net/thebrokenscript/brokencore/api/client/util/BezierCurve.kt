package net.thebrokenscript.brokencore.api.client.util

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.jsonArray
import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.dsl.line
import net.thebrokenscript.brokencore.api.dsl.loadJson
import net.thebrokenscript.brokencore.api.dsl.toJson
import org.joml.Vector2d
import java.awt.Point

/**
 * Cubic 2d Bézier curve
 */
class BezierCurve(
    var startX: Double,
    var startY: Double,
    var endX: Double,
    var endY: Double,
    var ctrlAX: Double,
    var ctrlAY: Double,
    var ctrlBX: Double,
    var ctrlBY: Double,
) {
    constructor(start: Vector2d, end: Vector2d, ctrlA: Vector2d, ctrlB: Vector2d) : this(
        start.x,
        start.y,
        end.x,
        end.y,
        ctrlA.x,
        ctrlA.y,
        ctrlB.x,
        ctrlB.y
    )

    var ctrlB: Vector2d
        get() = Vector2d(ctrlBX, ctrlBY)
        set(v) {
            ctrlBX = v.x
            ctrlBY = v.y
        }

    var ctrlA: Vector2d
        get() = Vector2d(ctrlAX, ctrlAY)
        set(v) {
            ctrlAX = v.x
            ctrlAY = v.y
        }
    var start: Vector2d
        get() = Vector2d(startX, startY)
        set(v) {
            startX = v.x
            startY = v.y
        }
    var end: Vector2d
        get() = Vector2d(endX, endY)
        set(v) {
            endX = v.x
            endY = v.y
        }

    fun render(
        guiGraphics: GuiGraphics,
        xOffset: Int,
        yOffset: Int,
        points: Int,
        scale: Vector2d,
        zIndex: Int,
        thickness: Float,
        r: Float = 1f,
        g: Float = 1f,
        b: Float = 1f,
        a: Float = 1f
    ) {
        val ofs = Vector2d(xOffset.toDouble(), yOffset.toDouble())
        repeat(points) {
            val curr = getPoint(it.toFloat() / points).mul(scale).add(ofs)
            val next = getPoint((it + 1f) / points).mul(scale).add(ofs)
            guiGraphics.line(
                curr.x.toFloat(),
                curr.y.toFloat(),
                next.x.toFloat(),
                next.y.toFloat(),
                zIndex,
                thickness,
                r,
                g,
                b,
                a
            )
        }

    }

    fun getClosestPoint(
        fromX: Double,
        fromY: Double,
        precisionPoints: Int
    ): Vector2d {
        val d = 1.0 / precisionPoints.toDouble()
        var x: Double
        var y: Double
        var delta: Double
        var best = 0.0
        var bestDistance = Double.POSITIVE_INFINITY
        var currentDistance: Double
        for (i in 0..precisionPoints) {
            delta = i * d
            //B(t) = (1-t)**3 p0 + 3(1 - t)**2 t P1 + 3(1-t)t**2 P2 + t**3 P3
            x =
                (1 - delta) * (1 - delta) * (1 - delta) * startX + 3 * (1 - delta) * (1 - delta) * delta * endX + 3 * (1 - delta) * delta * delta * ctrlAX + delta * delta * delta * ctrlBX
            y =
                (1 - delta) * (1 - delta) * (1 - delta) * startY + 3 * (1 - delta) * (1 - delta) * delta * endY + 3 * (1 - delta) * delta * delta * ctrlAY + delta * delta * delta * ctrlBY
            currentDistance = Point.distanceSq(x, y, fromX, fromY)
            if (currentDistance < bestDistance) {
                bestDistance = currentDistance
                best = delta
            }
        }
        return getPoint(best)
    }

    /**
     * Calculates a single point on a Cubic Bézier curve.
     * @param delta Interpolation delta in range of 0.0-1.0
     */
    fun getPoint(delta: Number): Vector2d {
        val delta = delta.toDouble()
        val u = 1 - delta
        val tt = delta * delta
        val uu = u * u
        val uuu = uu * u
        val ttt = tt * delta
        val x: Double = uuu * endX + 3 * uu * delta * ctrlBX + 3 * u * tt * ctrlAX + ttt * startX
        val y: Double = uuu * endY + 3 * uu * delta * ctrlBY + 3 * u * tt * ctrlAY + ttt * startY
        return Vector2d(x, y)
    }

    fun toJson() = buildJsonArray {
        add(start.toJson())
        add(end.toJson())
        add(ctrlA.toJson())
        add(ctrlB.toJson())
    }

    fun loadJson(jsonArray: JsonArray): BezierCurve {
        start = Vector2d().loadJson(jsonArray[0].jsonArray)
        end = Vector2d().loadJson(jsonArray[1].jsonArray)
        ctrlA = Vector2d().loadJson(jsonArray[2].jsonArray)
        ctrlB = Vector2d().loadJson(jsonArray[3].jsonArray)
        return this
    }

    companion object {
        fun fromJson(jsonArray: JsonArray): BezierCurve {
            val s = Vector2d().loadJson(jsonArray[0].jsonArray)
            val e = Vector2d().loadJson(jsonArray[1].jsonArray)
            val a = Vector2d().loadJson(jsonArray[2].jsonArray)
            val b = Vector2d().loadJson(jsonArray[3].jsonArray)
            return BezierCurve(s, e, a, b)
        }
    }
}