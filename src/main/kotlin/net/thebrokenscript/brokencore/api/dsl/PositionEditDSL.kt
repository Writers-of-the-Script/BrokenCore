@file:JvmName("PositionUtil")
@file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

fun Vec2.withY(y: Number) = Vec3(x.toDouble(), y.toDouble(), this.y.toDouble())

fun Vec3.withY(value: Number): Vec3 = with(Direction.Axis.Y, value.toDouble())

fun Vector3d.setY(y: Number): Vector3d = this.apply { this.y = y.toDouble() }

fun BlockPos.withX(x: Number) = BlockPos(x.toInt(), y, z)
fun BlockPos.withY(y: Number) = BlockPos(x, y.toInt(), z)
fun BlockPos.withZ(z: Number) = BlockPos(x, y, z.toInt())
