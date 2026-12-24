package net.thebrokenscript.brokencore.impl.debug.gizmos.rendering

import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoPrimitives
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

class DrawableGizmoPrimitives : GizmoPrimitives {
    var isEmpty: Boolean = true
        private set

    val opaque = Group(true)
    val translucent = Group(false)

    private fun getGroup(color: Int) = if (ARGB.alpha(color) < 255) translucent else opaque

    override fun addPoint(pos: Vec3, color: Int, size: Float) {
        this.getGroup(color).points.add(Point(pos, color, size))
        this.isEmpty = false
    }

    override fun addLine(
        start: Vec3, end: Vec3, color: Int, width: Float
    ) {
        this.getGroup(color).lines.add(Line(start, end, color, width))
        this.isEmpty = false
    }

    override fun addTriangleFan(points: Array<Vec3>, color: Int) {
        this.getGroup(color).triangleFans.add(TriangleFan(points, color))
        this.isEmpty = false
    }

    override fun addQuad(
        a: Vec3, b: Vec3, c: Vec3, d: Vec3, color: Int
    ) {
        this.getGroup(color).quads.add(Quad(a, b, c, d, color))
        this.isEmpty = false
    }

    override fun addText(
        pos: Vec3, text: String, style: TextGizmo.Style
    ) {
        this.getGroup(style.color).texts.add(Text(pos, text, style))
        this.isEmpty = false
    }

    fun submit(collector: SubmitNodeCollector, onTop: Boolean) {
        if (!isEmpty) {
            collector.submitGizmoPrimitives(opaque, onTop)
            collector.submitGizmoPrimitives(translucent, onTop)
        }
    }

    @JvmRecord
    data class Group @JvmOverloads constructor(
        val opaque: Boolean,
        val lines: MutableList<Line> = mutableListOf(),
        val quads: MutableList<Quad> = mutableListOf(),
        val triangleFans: MutableList<TriangleFan> = mutableListOf(),
        val texts: MutableList<Text> = mutableListOf(),
        val points: MutableList<Point> = mutableListOf()
    )

    @JvmRecord
    data class Line(val start: Vec3, val end: Vec3, val color: Int, val width: Float)

    @JvmRecord
    data class Point(val pos: Vec3, val color: Int, val size: Float)

    @JvmRecord
    data class Quad(val a: Vec3, val b: Vec3, val c: Vec3, val d: Vec3, val color: Int)

    @JvmRecord
    data class Text(val pos: Vec3, val text: String, val style: TextGizmo.Style)

    @JvmRecord
    data class TriangleFan(val points: Array<Vec3>, val color: Int) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as TriangleFan

            if (color != other.color) return false
            if (!points.contentEquals(other.points)) return false

            return true
        }

        override fun hashCode(): Int {
            var result = color
            result = 31 * result + points.contentHashCode()
            return result
        }
    }
}
