@file:JvmName("ParticleUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.particles.ParticleOptions
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.Vec3
import java.util.function.Supplier

fun <T : ParticleOptions> ServerLevel.sendParticles(
    type: T, pos: Vec3, particleCount: Number, offset: Vec3, speed: Number
): Int =
    sendParticles(type, pos.x, pos.y, pos.z, particleCount.toInt(), offset.x, offset.y, offset.z, speed.toDouble())

fun <T : ParticleOptions> ServerLevel.sendParticles(
    type: Supplier<T>, pos: Vec3, particleCount: Number, offset: Vec3, speed: Number
): Int = sendParticles(type.get(), pos, particleCount, offset, speed)
