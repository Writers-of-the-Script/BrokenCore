package net.thebrokenscript.brokencore.api.structure_nodes.util

import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.X
import net.thebrokenscript.brokencore.api.dsl.Y
import net.thebrokenscript.brokencore.api.dsl.Z
import net.thebrokenscript.brokencore.api.dsl.move
import org.joml.RayAabIntersection
import org.joml.Vector3d

@UnfinishedApi
class StructureNodelet {
    private val internalPosition = Vector3d(0.0)
    var x by internalPosition.X
    var y by internalPosition.Y
    var z by internalPosition.Z
    val position get() = Vec3(x, y, z)

    val box get() = DEFAULT_AABB.move(internalPosition)

    fun drag(player: Player) {


    }

    fun testRay(intersection: RayAabIntersection): Boolean {
        val box = box
        return intersection.test(
            box.minX.toFloat(),
            box.minY.toFloat(),
            box.minZ.toFloat(),
            box.maxX.toFloat(),
            box.maxY.toFloat(),
            box.maxZ.toFloat()
        )
    }
    companion object {
        const val DEFAULT_BOUNDS = 0.25
        val DEFAULT_AABB = AABB(
            -DEFAULT_BOUNDS, -DEFAULT_BOUNDS, -DEFAULT_BOUNDS,
            DEFAULT_BOUNDS, DEFAULT_BOUNDS, DEFAULT_BOUNDS
        )
    }
}