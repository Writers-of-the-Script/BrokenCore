@file:JvmName("BlockHItResultUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult


val BlockHitResult.missed get() = type == HitResult.Type.MISS
val BlockHitResult.hitBlock get() = type == HitResult.Type.BLOCK
val BlockHitResult.hitEntity get() = type == HitResult.Type.ENTITY
