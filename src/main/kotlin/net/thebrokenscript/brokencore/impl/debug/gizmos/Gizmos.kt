package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import java.lang.AutoCloseable

object Gizmos {
    private val collector = ThreadLocal<GizmoCollector>()

    @JvmStatic
    fun withCollector(collector: GizmoCollector): TemporaryCollection {
        val result = TemporaryCollection()
        Gizmos.collector.set(collector)
        return result
    }

    fun addGizmo(gizmo: Gizmo): GizmoProperties {
        val collector = collector.get()
        checkNotNull(collector != null) { "Gizmos cannot be created here! No GizmoCollector has been registered." }
        return collector.add(gizmo)
    }

    fun cuboid(aabb: AABB, style: GizmoStyle): GizmoProperties = cuboid(aabb, style, false)

    fun cuboid(aabb: AABB, style: GizmoStyle, coloredCorner: Boolean): GizmoProperties =
        addGizmo(CuboidGizmo(aabb, style, coloredCorner))

    fun cuboid(blockPos: BlockPos, style: GizmoStyle): GizmoProperties = cuboid(AABB(blockPos), style)

    fun cuboid(blockPos: BlockPos, padding: Float, style: GizmoStyle): GizmoProperties =
        cuboid(AABB(blockPos).inflate(padding.toDouble()), style)

    fun circle(pos: Vec3, radius: Float, style: GizmoStyle): GizmoProperties = addGizmo(CircleGizmo(pos, radius, style))

    fun line(start: Vec3, end: Vec3, argb: Int): GizmoProperties = addGizmo(LineGizmo(start, end, argb, 3.0f))

    fun line(start: Vec3, end: Vec3, argb: Int, width: Float): GizmoProperties =
        addGizmo(LineGizmo(start, end, argb, width))

    fun arrow(start: Vec3, end: Vec3, argb: Int): GizmoProperties = addGizmo(ArrowGizmo(start, end, argb, 2.5f))

    fun arrow(start: Vec3, end: Vec3, argb: Int, width: Float): GizmoProperties =
        addGizmo(ArrowGizmo(start, end, argb, width))

    fun rect(cuboidCornerA: Vec3, cuboidCornerB: Vec3, face: Direction, style: GizmoStyle): GizmoProperties =
        addGizmo(RectGizmo.fromCuboidFace(cuboidCornerA, cuboidCornerB, face, style))

    fun rect(cornerA: Vec3, cornerB: Vec3, cornerC: Vec3, cornerD: Vec3, style: GizmoStyle): GizmoProperties =
        addGizmo(RectGizmo(cornerA, cornerB, cornerC, cornerD, style))

    fun point(position: Vec3, argb: Int, size: Float): GizmoProperties = addGizmo(PointGizmo(position, argb, size))

    fun billboardTextOverBlock(text: String, pos: BlockPos, row: Int, color: Int, scale: Float): GizmoProperties {
        val firstRowStartPosition = 1.3
        val rowHeight = 0.2

        val properties = billboardText(
            text,
            Vec3.atLowerCornerWithOffset(pos, 0.5, firstRowStartPosition + row * rowHeight, 0.5),
            TextGizmo.Style.forColorAndCentered(color).withScale(scale)
        )

        properties.setAlwaysOnTop()

        return properties
    }

    fun billboardTextOverMob(entity: Entity, row: Int, text: String, color: Int, scale: Float): GizmoProperties {
        val firstRowStartPosition = 2.4
        val rowHeight = 0.25
        val x = entity.blockX + 0.5
        val y = entity.y + firstRowStartPosition + row * rowHeight
        val z = entity.blockZ + 0.5
        val textAdjustLeft = 0.5f

        val properties = billboardText(
            text, Vec3(x, y, z), TextGizmo.Style.forColor(color).withScale(scale).withLeftAlignment(textAdjustLeft)
        )

        properties.setAlwaysOnTop()

        return properties
    }

    fun billboardText(name: String, pos: Vec3, style: TextGizmo.Style): GizmoProperties =
        addGizmo(TextGizmo(pos, name, style))

    class TemporaryCollection : AutoCloseable {
        private val old: GizmoCollector? = collector.get()
        private var closed = false

        override fun close() {
            if (!this.closed) {
                this.closed = true
                collector.set(this.old)
            }
        }
    }
}