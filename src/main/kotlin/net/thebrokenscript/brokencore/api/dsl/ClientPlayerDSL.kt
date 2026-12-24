@file:JvmName("ClientPlayerUtil")
package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.call
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import kotlin.math.cos

@SideOnly(Side.CLIENT) fun LocalPlayer.send(msg: Component) = sendSystemMessage(msg)
@SideOnly(Side.CLIENT) fun LocalPlayer.send(msg: String) = send(msg.c)

@SideOnly(Side.CLIENT)
fun LocalPlayer.changeFirstPersonModel(b: Boolean) {
    if (level() != null) {
        ClientEvents.CINEMATIC_BODY_VISIBILITY.call(ClientEvents.BodyVisibility(b))
    }
}

@SideOnly(Side.CLIENT)
fun LocalPlayer.isEntityInFovCone(entity: Entity, fovDegrees: Double? = null): Boolean {
    if (level().dimension() != entity.level().dimension()) return false

    val fovOptions = MC.options.fov().get().toDouble()

    if (fovOptions == 0.0 && fovDegrees == null) return false
    val fov = fovDegrees ?: fovOptions

    val eyePos = eyePosition
    val toEntity = entity.position().subtract(eyePos).normalize()
    val lookVec = getViewVector(1f).normalize()

    val dot = lookVec.dot(toEntity)
    val threshold = cos(Math.toRadians(fov / 1.5))

    return if (dot >= threshold) hasLineOfSight(entity) else false
}
