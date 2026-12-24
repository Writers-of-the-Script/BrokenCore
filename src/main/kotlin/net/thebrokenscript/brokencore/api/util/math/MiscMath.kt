package net.thebrokenscript.brokencore.api.util.math

import net.minecraft.util.Mth
import org.joml.Vector3d
import kotlin.math.pow

object MiscMath {


    /**
     * Y components do not matter here and are only included for convenience when passing params
     */
    fun paraboloid(pos: Vector3d, start: Vector3d, end: Vector3d, apexHeight: Double): Double {
        val centerX = Mth.lerp(0.5, start.x, end.x)
        val centerZ = Mth.lerp(0.5, start.z, end.z)
        return pos.y + paraboloid(pos.x - centerX, pos.z - centerZ, apexHeight, apexHeight)
    }

    fun paraboloid(x: Double, z: Double, xWidth: Double, zWidth: Double): Double {
        return x.pow(2) / xWidth.pow(2) + z.pow(2) / zWidth.pow(2)
    }
}