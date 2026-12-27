package net.thebrokenscript.brokencore.api.gravity

import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt
import kotlin.math.abs

object SprintDust {
    @JvmField
    val UP : Vec3 = Vec3(0.0, 1.0, 0.0)
    @JvmField
    val SPAWN_UP : ThreadLocal<Vec3> = ThreadLocal()

    @JvmStatic
    fun tilted(grav: EntityGravityExt): Boolean {
        val frame = grav.`bc$getFrame`()

        return abs(frame.x()) > 1.0E-8 || abs(frame.z()) > 1.0E-8
    }
}