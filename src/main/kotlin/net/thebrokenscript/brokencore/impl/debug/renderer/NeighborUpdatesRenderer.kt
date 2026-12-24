package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions

object NeighborUpdatesRenderer : DebugRenderer(DebugOptions.NEIGHBOR_UPDATES) {
    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val shrinkTime = DebugSubscriptions.NEIGHBOR_UPDATES.expireAfterTicks
        val shrinkSpeed = 1.0 / (shrinkTime * 2)
        val lastUpdates = mutableMapOf<BlockPos, LastUpdate>()

        values.forEachEvent(DebugSubscriptions.NEIGHBOR_UPDATES) { blockPos, remainingTicks, totalLifetime ->
            val age = (totalLifetime - remainingTicks).toLong()
            val last = lastUpdates.getOrDefault(blockPos, LastUpdate.NONE)

            lastUpdates[blockPos] = last.tryCount(age.toInt())
        }

        for ((pos, lastUpdate) in lastUpdates) {
            val aabb = AABB(pos).inflate(0.002).deflate(shrinkSpeed * lastUpdate.age)

            Gizmos.cuboid(aabb, GizmoStyle.stroke(-1))
        }

        for ((pos, lastUpdate) in lastUpdates) {
            Gizmos.billboardText(lastUpdate.count.toString(), Vec3.atCenterOf(pos), TextGizmo.Style.whiteAndCentered())
        }
    }

    @JvmRecord
    private data class LastUpdate(val count: Int, val age: Int) {
        fun tryCount(age: Int) = if (age == this.age) {
            LastUpdate(this.count + 1, age)
        } else {
            if (age < this.age) LastUpdate(1, age) else this
        }

        companion object {
            val NONE = LastUpdate(0, Int.MAX_VALUE)
        }
    }
}