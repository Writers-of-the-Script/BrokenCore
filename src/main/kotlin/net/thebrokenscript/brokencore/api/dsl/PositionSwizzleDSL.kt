@file:JvmName("PositionUtil")
@file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Vector2f
import org.joml.Vector3f
import org.joml.Vector4f

val Vec3.xz get() = Vec2(x.toFloat(), z.toFloat())
val Vector4f.xy get() = Vector2f(x, y)
val Vector4f.xyz get() = Vector3f(x, y, z)
val Vector4f.zw get() = Vector2f(z, w)
val Vector3f.xz get() = Vector2f(x, z)
