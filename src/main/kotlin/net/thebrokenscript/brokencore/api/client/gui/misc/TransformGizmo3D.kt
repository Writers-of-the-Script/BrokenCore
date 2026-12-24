package net.thebrokenscript.brokencore.api.client.gui.misc

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.core.Direction.Axis
import net.minecraft.world.phys.shapes.Shapes
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode3D
import net.thebrokenscript.brokencore.api.client.gui.util.HierarchyScreen
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.worldProjectionMatrix
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.axesByLargest
import net.thebrokenscript.brokencore.api.dsl.line
import net.thebrokenscript.brokencore.api.render.CensorQuad
import net.thebrokenscript.brokencore.api.util.math.getAngleTo
import net.thebrokenscript.brokencore.api.util.math.getCursorWorldDirAndPos
import net.thebrokenscript.brokencore.api.util.math.rayCastAtCursor
import org.joml.Matrix4f
import org.joml.Vector2f
import org.joml.Vector3f
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class TransformGizmo3D(screen: HierarchyScreen, val projMat: Matrix4f = MC.worldProjectionMatrix) :
    AbstractGuiNode3D(screen), GuiEventListener {
    override val category: String = ""
    private var hoveredRingAxis: Axis? = null
    private var hoveredArrowAxis: Axis? = null
    private var rotating = false
    private var translating = false
    private val dragging get() = rotating || translating
    private val planeClickPos = Vector2f(0f)
    private val worldClickPos = Vector3f(0f)
    private var clickAngle = 0f
    private val dragPos = Vector3f(0f)

    private val debugHoverDisplay = mapOf(
        Axis.X to Vector3f(0f),
        Axis.Y to Vector3f(0f),
        Axis.Z to Vector3f(0f)
    )

    @Volatile
    private var ringShapes = mapOf(
        Axis.X to Shapes.box(x - RING_MAX_DIST, y, z, x + RING_MAX_DIST, y, z),
        Axis.Y to Shapes.box(x, y - RING_MAX_DIST, z, x, y + RING_MAX_DIST, z),
        Axis.Z to Shapes.box(x, y, z - RING_MAX_DIST, x, y, z + RING_MAX_DIST),
    )

    @Volatile
    private var arrowShapes = mapOf(
        Axis.X to Shapes.box(
            x + ARROW_DIST,
            y - ARROW_DIST,
            z - ARROW_DIST,
            x + ARROW_DIST * 2,
            y + ARROW_DIST,
            z + ARROW_DIST
        ),
        Axis.Y to Shapes.box(
            x - ARROW_DIST,
            y + ARROW_DIST,
            z - ARROW_DIST,
            x + ARROW_DIST,
            y + ARROW_DIST * 2,
            z + ARROW_DIST
        ),
        Axis.Z to Shapes.box(
            x - ARROW_DIST,
            y - ARROW_DIST,
            z + ARROW_DIST,
            x + ARROW_DIST,
            y + ARROW_DIST,
            z + ARROW_DIST * 2
        ),
    )

    fun updateShapes() {
        if (!translating) {
            arrowShapes = mapOf(
                Axis.X to Shapes.box(
                    x + ARROW_DIST,
                    y - ARROW_DIST,
                    z - ARROW_DIST,
                    x + ARROW_DIST * 2,
                    y + ARROW_DIST,
                    z + ARROW_DIST
                ),
                Axis.Y to Shapes.box(
                    x - ARROW_DIST,
                    y + ARROW_DIST,
                    z - ARROW_DIST,
                    x + ARROW_DIST,
                    y + ARROW_DIST * 2,
                    z + ARROW_DIST
                ),
                Axis.Z to Shapes.box(
                    x - ARROW_DIST,
                    y - ARROW_DIST,
                    z + ARROW_DIST,
                    x + ARROW_DIST,
                    y + ARROW_DIST,
                    z + ARROW_DIST * 2
                ),
            )
            ringShapes = mapOf(
                Axis.X to Shapes.box(x - RING_MAX_DIST, y, z, x + RING_MAX_DIST, y, z),
                Axis.Y to Shapes.box(x, y - RING_MAX_DIST, z, x, y + RING_MAX_DIST, z),
                Axis.Z to Shapes.box(x, y, z - RING_MAX_DIST, x, y, z + RING_MAX_DIST),
            )
        }
    }

    override var x: Double
        get() = super.x
        set(v) {
            super.x = v
            updateShapes()
        }
    override var y: Double
        get() = super.y
        set(v) {
            super.y = v
            updateShapes()
        }
    override var z: Double
        get() = super.z
        set(v) {
            super.z = v
            updateShapes()
        }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        var hitRing = false
        var resultAxis: Axis? = null
        if (!dragging) {
            val dirPos = getCursorWorldDirAndPos(projMat)
            val dist = dirPos.second.distance(positionF) + 10
            for (axis in dirPos.first.axesByLargest.reversed()) {
                if (arrowShapes[axis]!!.rayCastAtCursor(dist) != null) {
                    resultAxis = axis
                    break
                }
                val ringHitPos = ringShapes[axis]!!.rayCastAtCursor(dist)?.hitPos ?: continue
                val dist = ringHitPos.distanceSquared(positionF)
                if (dist in RING_MIN_SQ..RING_MAX_SQ) {
                    resultAxis = axis
                    hitRing = true
                    break
                }
            }
            if (hitRing) {
                hoveredRingAxis = resultAxis
                hoveredArrowAxis = null
            } else {
                hoveredArrowAxis = resultAxis
                hoveredRingAxis = null
            }
        } else if (rotating && hoveredRingAxis != null) {
            val dirPos = getCursorWorldDirAndPos(projMat)
            val dist = dirPos.second.distance(positionF) + 10
            ringShapes[hoveredRingAxis]!!.rayCastAtCursor(dist)?.hitPos?.let {

            }

        }
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        fun update(axis: Axis, rings: Boolean) {
            val arr = if (rings) ringShapes else arrowShapes
            val dirPos = getCursorWorldDirAndPos(projMat)
            val dist = dirPos.second.distance(positionF) + 10
            arr[axis]!!.rayCastAtCursor(dist)?.hitPos?.let {
                when (axis) {
                    Axis.X -> planeClickPos.set(it.x, it.y)
                    Axis.Y -> planeClickPos.set(it.x, it.z)
                    Axis.Z -> planeClickPos.set(it.z, it.y)
                }
                val selfPos = when (axis) {
                    Axis.X -> Vector2f(x.toFloat(), y.toFloat())
                    Axis.Y -> Vector2f(x.toFloat(), z.toFloat())
                    Axis.Z -> Vector2f(z.toFloat(), y.toFloat())
                }
                worldClickPos.set(it)
                clickAngle = getAngleTo(planeClickPos, selfPos)
            }
        }
        if (button == 0) {
            hoveredArrowAxis?.let { update(it, false) }
            hoveredRingAxis?.let { update(it, true) }
        }
        return true
    }

    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Double,
        globalY: Double,
        globalZ: Double
    ) {
        val buf = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL)

        repeat(RING_DETAIL) {
            val next = if (it == RING_DETAIL - 1) 0 else it + 1
            val x1 = (COS_TABLE[it] * RING_RADIUS).toFloat()
            val y1 = (SIN_TABLE[it] * RING_RADIUS).toFloat()
            val x2 = (COS_TABLE[next] * RING_RADIUS).toFloat()
            val y2 = (SIN_TABLE[next] * RING_RADIUS).toFloat()

            Axis.entries.forEach { axis ->
                val rgb = if (hoveredRingAxis == axis) Vector3f(1f, 1f, 1f) else when (axis) {
                    Axis.X -> Vector3f(1f, 0f, 0f)
                    Axis.Y -> Vector3f(0f, 1f, 0f)
                    Axis.Z -> Vector3f(0f, 0f, 1f)
                }
                val s = CensorQuad.projectPositionToScreen(
                    when (axis) {
                        Axis.X -> Vector3f(x1, y1, 0f)
                        Axis.Y -> Vector3f(x1, 0f, y1)
                        Axis.Z -> Vector3f(0f, y1, x1)
                    }.add(positionF).negate()
                )
                val e = CensorQuad.projectPositionToScreen(
                    when (axis) {
                        Axis.X -> Vector3f(x2, y2, 0f)
                        Axis.Y -> Vector3f(x2, 0f, y2)
                        Axis.Z -> Vector3f(0f, y2, x2)
                    }.add(positionF).negate()
                )
                if (s.z > 0 || e.z > 0) guiGraphics.line(s.x, s.y, e.x, e.y, 0, 2f, rgb.x, rgb.y, rgb.z, 1f)

            }
        }
        super.render(guiGraphics, mouseX, mouseY, partialTick, globalX, globalY, globalZ)
    }

    override fun setFocused(p0: Boolean) {}

    override fun isFocused() = false


    private companion object {
        const val RING_MIN_DIST = 2f
        const val RING_MAX_DIST = 2.125f
        const val RING_THICKNESS = RING_MAX_DIST - RING_MIN_DIST
        const val RING_RADIUS = RING_MIN_DIST + (RING_THICKNESS / 2f)
        const val ARROW_SELECT_DIST = 0.1f
        const val ARROW_DIST = 1f
        const val RING_MIN_SQ = RING_MIN_DIST * RING_MAX_DIST
        const val RING_MAX_SQ = RING_MAX_DIST * RING_MAX_DIST
        const val ARROW_SQ = ARROW_SELECT_DIST * ARROW_SELECT_DIST
        const val RING_DETAIL = 32
        @JvmField
        val SIN_TABLE = buildList {
            // for some reason I really wanted to make this class with a likely small amount of use cases
            // and generally small screen time, turbo optimized. idk ask my brain ig
            repeat(RING_DETAIL) {
                add(sin(it / RING_DETAIL.toFloat() * PI * 2))
            }
        }
        @JvmField
        val COS_TABLE = buildList {
            repeat(RING_DETAIL) {
                add(cos(it / RING_DETAIL.toFloat() * PI * 2))
            }
        }
    }

}