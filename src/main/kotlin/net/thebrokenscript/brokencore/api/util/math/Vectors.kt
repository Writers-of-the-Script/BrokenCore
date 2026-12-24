package net.thebrokenscript.brokencore.api.util.math

import net.minecraft.world.phys.Vec3

object Vectors {
    fun all(value: Number) = Vec3(value.toDouble(), value.toDouble(), value.toDouble())
    fun of(x: Number, y: Number, z: Number) = Vec3(x.toDouble(), y.toDouble(), z.toDouble())
}
