@file:JvmName("PhysUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult

infix fun AABB.intersects(other: AABB) = intersects(other)

val BlockHitResult.hitPosOrNull get() = if (type == HitResult.Type.MISS) null else blockPos
