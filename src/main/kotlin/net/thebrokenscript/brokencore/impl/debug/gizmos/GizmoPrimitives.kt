package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.world.phys.Vec3

interface GizmoPrimitives {
    fun addPoint(pos: Vec3, color: Int, size: Float)
    fun addLine(start: Vec3, end: Vec3, color: Int, width: Float)
    fun addTriangleFan(points: Array<Vec3>, color: Int)
    fun addQuad(a: Vec3, b: Vec3, c: Vec3, d: Vec3, color: Int)
    fun addText(pos: Vec3, text: String, style: TextGizmo.Style)
}