@file:JvmName("SoundUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.phys.Vec3

fun LevelAccessor.playSound(
    pos: Vec3, sound: SoundEvent, volume: Float = 1f, pitch: Float = 1f, source: SoundSource = SoundSource.NEUTRAL
) {
    if (this is Level) {
        tryPlaySound(pos, sound, volume, pitch, source)
    }
}

fun LevelAccessor.tryBroadcastSound(
    sound: SoundEvent, volume: Float = 1f, pitch: Float = 1f, source: SoundSource = SoundSource.NEUTRAL
) = tryBroadcastSound(Holder.direct(sound), volume, pitch, source)

fun LevelAccessor.tryBroadcastSound(
    sound: Holder<SoundEvent>, volume: Float = 1f, pitch: Float = 1f, source: SoundSource = SoundSource.NEUTRAL
) = (this as? ServerLevel)?.players()?.forEach { it.trySendSound(sound, volume, pitch, source) }

fun LevelAccessor.tryBroadcastSoundInRange(
    pos: Vec3,
    range: Number,
    sound: SoundEvent,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.NEUTRAL
) = tryBroadcastSoundInRange(pos, range, Holder.direct(sound), volume, pitch, source)

fun LevelAccessor.tryBroadcastSoundInRange(
    pos: Vec3,
    range: Number,
    sound: Holder<SoundEvent>,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.NEUTRAL
) = (this as? ServerLevel)?.findPlayersInRange(pos, range)
    ?.forEach { it.trySendSound(sound, volume, pitch, source, pos) }

fun LevelAccessor.playSound(
    pos: Vec3,
    sound: Holder<SoundEvent>,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.NEUTRAL
) = playSound(pos, sound.value(), volume, pitch, source)

fun Level.tryPlaySound(
    pos: Vec3, sound: SoundEvent, volume: Float = 1f, pitch: Float = 1f, source: SoundSource = SoundSource.NEUTRAL
) {
    if (!isClientSide()) {
        playSound(null, BlockPos.containing(pos), sound, source, volume, pitch)
    }
}
