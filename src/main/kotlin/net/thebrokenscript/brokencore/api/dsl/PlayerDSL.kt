@file:JvmName("PlayerUtil")
@file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.RelativeMovement
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.level.Level
import net.minecraft.world.level.portal.DimensionTransition
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.animation.PlayerAnimationAPI
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue
import net.thebrokenscript.brokencore.api.entity.base.BaseMonster
import net.thebrokenscript.brokencore.api.global.toRadians
import net.thebrokenscript.brokencore.api.registry.util.ChaseSightTracker
import net.thebrokenscript.brokencore.impl.registry.BCPackets
import net.thebrokenscript.brokencore.impl.registry.BCTags
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

fun Player.effect(
    fx: Holder<MobEffect>, duration: Int = 1, amplifier: Int = 1, ambient: Boolean = false, visible: Boolean = false
) = addEffect(MobEffectInstance(fx, duration, amplifier, ambient, visible))

fun ServerPlayer.smoothTeleport(targetPos: Vec3) = teleportTo(
    serverLevel(),
    targetPos.x,
    targetPos.y,
    targetPos.z,
    EnumSet.of(
        RelativeMovement.X_ROT,
        RelativeMovement.Y_ROT,
        RelativeMovement.X,
        RelativeMovement.Y,
        RelativeMovement.Z
    ),
    yRot,
    xRot
)

fun Player.clearChaseSightTracker() {
    when (this) {
        is ServerPlayer -> this.trySendCustomPacket(BCPackets.CLEAR_SIGHT_PACKET)
        else -> ChaseSightTracker.clearAll()
    }
}

fun Player.changeFirstPersonModel(b: Boolean) {
    this.trySendCustomPacket(BCPackets.CHANGE_BODY_VISIBILITY.of(b))
}

@JvmOverloads
fun Player.sendTo(dest: ResourceKey<Level>, pos: Vec3 = position()): Boolean {
    if (this !is ServerPlayer) return false
    if (level().dimension() == dest) return false
    if (this.isChangingDimension) return false

    val nextLevel = server.getLevel(dest) ?: return false

    this.server.queue.add(1) {
        changeDimension(
            DimensionTransition(nextLevel, pos, deltaMovement, yRot, xRot, DimensionTransition.PLACE_PORTAL_TICKET)
        )
    }
    return true
}

fun Player.awardAdvancement(location: ResourceLocation) {
    if (this !is ServerPlayer) return

    val advancement = server.advancements.get(location) ?: return
    val progress = advancements.getOrStartProgress(advancement)

    if (!progress.isDone) progress.remainingCriteria.forEach { advancements.award(advancement, it) }
}

var Player.gameMode: GameType?
    get() {
        if (this is ServerPlayer) {
            return gameMode.gameModeForPlayer
        }

        return Minecraft.getInstance().connection!!.getPlayerInfo(gameProfile.id)?.gameMode
    }
    set(value) {
        if (this is ServerPlayer && value != null) {
            setGameMode(value)
        }
    }

fun ServerPlayer.kick(text: Component) {
    if (server.isSingleplayer) {
        server.saveEverything(true, true, true)
    }
    connection.send(ClientboundDisconnectPacket(text))
}

fun ServerPlayer.animate(layer: ResourceLocation, animation: String, loop: Boolean, syncCamera: Boolean, bodyVisible: Boolean) = PlayerAnimationAPI.animatePlayer(this, layer, animation, loop, syncCamera, bodyVisible)

/**
 * Mainly for stopping looping player animations, but can be used to stop player animations early
 */
fun ServerPlayer.stopAnimating() = PlayerAnimationAPI.stopAnimatingPlayer(this)

fun Player.giveItem(stack: ItemStack) {
    if (canTakeItem(stack)) {
        addItem(stack)
    } else {
        level().tryDropItems(position(), stack)
    }
}

fun Player.behind(distance: Double = 1.0): Vec3 {
    val rot = (yHeadRot - 90.0).toRadians
    return Vec3(cos(rot), 0.0, sin(rot)).scale(distance).add(position())
}

fun Player.hasLineOfSightThroughTransparent(target: BaseMonster): Boolean {
    val level = level() ?: return false
    val start = eyePosition
    val end = target.position().add(0.0, (target.eyeHeight / 2).toDouble(), 0.0)

    val dir = end.subtract(start)
    val distance = dir.length()
    val steps = (distance * 10).toInt() // 10 steps per block

    if (steps == 0) return true // Same position

    val stepVec = dir.scale(1.0 / steps)
    var current = start

    repeat(steps) {
        val pos = BlockPos.containing(current.x, current.y, current.z)
        val state = level.getBlockState(pos)

        if (!state.isAir) {
            val hasCollision = !state.getCollisionShape(level, pos).isEmpty
            val isTransparent = state.`is`(BCTags.TRANSPARENT)

            if (hasCollision && !isTransparent) {
                return false
            }
        }

        current = current.add(stepVec)
    }

    return true
}
