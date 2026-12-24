package net.thebrokenscript.brokencore.api.util.math

import net.minecraft.core.BlockPos
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

object Boxes {
    fun aabb(center: Vec3, size: Number): AABB = AABB.ofSize(center, size.toDouble() * 2, size.toDouble() * 2, size.toDouble() * 2)
    fun bounding(center: BlockPos, size: Number): BoundingBox = BoundingBox(center).inflatedBy(size.toInt())
}
