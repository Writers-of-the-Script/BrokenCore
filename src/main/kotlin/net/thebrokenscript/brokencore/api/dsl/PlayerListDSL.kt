@file:JvmName("PlayerListUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.commands.arguments.EntityAnchorArgument
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.phys.Vec3

fun <T : Player> List<T>.lookAt(anchor: EntityAnchorArgument.Anchor, pos: Vec3) = forEach { it.lookAt(anchor, pos) }

fun <T : Player> List<T>.trySendOverlay(texture: ResourceLocation, duration: Long) =
    forEach { it.trySendOverlay(texture, duration) }

fun <T : Player> List<T>.tryClearOverlays() = forEach { it.tryClearOverlays() }
fun <T : Player> List<T>.tryCrash() = forEach { it.tryCrash() }

fun <T : Player> List<T>.trySendSound(
    level: LevelAccessor,
    sound: SoundEvent,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    seed: Long = level.random.nextLong()
) = forEach { it.trySendSound(sound, volume, pitch, source, it.position(), seed) }

fun <T : Player> List<T>.trySendSound(
    level: LevelAccessor,
    sound: Holder<SoundEvent>,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    seed: Long = level.random.nextLong()
) = forEach { it.trySendSound(sound, volume, pitch, source, it.position(), seed) }

fun <T : ServerPlayer> List<T>.sendSound(
    level: LevelAccessor,
    sound: SoundEvent,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    seed: Long = level.random.nextLong()
) = forEach { it.sendSound(sound, volume, pitch, source, it.position(), seed) }

fun <T : ServerPlayer> List<T>.sendSound(
    level: LevelAccessor,
    sound: Holder<SoundEvent>,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    seed: Long = level.random.nextLong()
) = forEach { it.sendSound(sound, volume, pitch, source, it.position(), seed) }

fun <T : ServerPlayer> List<T>.stopAllSounds() = forEach { it.stopAllSounds() }
fun <T : ServerPlayer> List<T>.kick(text: Component) = forEach { it.kick(text) }

