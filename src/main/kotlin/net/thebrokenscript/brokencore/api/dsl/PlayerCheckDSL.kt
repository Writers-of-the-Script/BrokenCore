@file:JvmName("PlayerUtil")
@file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.phys.Vec3

private const val LOOK_MARGIN = 0.025

fun Player.isLookingAt(entity: Entity, margin: Double = LOOK_MARGIN): Boolean {
    val normalizedView = getViewVector(1f).normalize()
    var center = Vec3(entity.x - x, entity.eyeY - eyeY, entity.z - z)
    val distance = center.length()

    center = center.normalize()

    val viewCenterDiff = normalizedView.dot(center)

    return if (viewCenterDiff > 1 - margin / distance) hasLineOfSight(entity) else false
}

fun Player.isLookingAtEntityHitbox(entity: Entity): Boolean {
    val eyePos = eyePosition
    val lookVec = getViewVector(1f).scale(1024.0)
    val targetVec = eyePos.add(lookVec)

    val result = ProjectileUtil.getEntityHitResult(
        level(), this, eyePos, targetVec, entity.boundingBox.inflate(0.25)
    ) { it === entity && it.isPickable }

    return if (result?.entity === entity) hasLineOfSight(entity) else false
}

fun Player.isMultiplayer() = server?.isSingleplayer == false
