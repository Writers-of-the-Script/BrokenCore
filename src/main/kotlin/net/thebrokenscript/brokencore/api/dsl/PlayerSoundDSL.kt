@file:JvmName("PlayerUtil")
@file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.Holder
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.media.sound.AudioEffectChain
import net.thebrokenscript.brokencore.api.media.sound.FancyEntitySoundData
import net.thebrokenscript.brokencore.api.media.sound.FancySoundData
import net.thebrokenscript.brokencore.impl.registry.BCPackets

fun Player.trySendSound(
    sound: SoundEvent,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    pos: Vec3 = position(),
    seed: Long = level().random.nextLong()
) {
    if (this is ServerPlayer) sendSound(sound, volume, pitch, source, pos, seed)
}

fun Player.trySendSound(
    sound: Holder<SoundEvent>,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    pos: Vec3 = position(),
    seed: Long = level().random.nextLong()
) {
    if (this is ServerPlayer) sendSound(sound, volume, pitch, source, pos, seed)
}


fun Player.trySendFancySound(
    soundEvent: SoundEvent,
    source: SoundSource,
    volume: Float,
    pitch: Float,
    looping: Boolean,
    persistAcrossDimensions: Boolean = false,
    effects: AudioEffectChain
) {
    if (this is ServerPlayer) {
        sendPacket(BCPackets.FANCY_SOUND.of(FancySoundData(
            soundEvent, source, volume, pitch, looping, 0.0, 0.0, 0.0, persistAcrossDimensions, effects
        )))
    }
}

fun Player.trySendFancySound(
    soundEvent: SoundEvent,
    source: SoundSource,
    volume: Float,
    pitch: Float,
    looping: Boolean,
    x: Double,
    y: Double,
    z: Double,
    persistAcrossDimensions: Boolean = false,
    effects: AudioEffectChain
) {
    if (this is ServerPlayer) {
        sendPacket(BCPackets.FANCY_SOUND.of(FancySoundData(
            soundEvent, source, volume, pitch, looping, x, y, z, persistAcrossDimensions, effects
        )))
    }
}

fun Player.trySendFancySound(
    soundEvent: SoundEvent,
    source: SoundSource,
    volume: Float,
    pitch: Float,
    looping: Boolean,
    entity: Entity,
    persistAcrossDimensions: Boolean = false,
    effects: AudioEffectChain
) {
    if (this is ServerPlayer) {
        sendPacket(BCPackets.FANCY_ENTITY_SOUND.of(
            FancyEntitySoundData(
                soundEvent, source, volume, pitch, looping, entity.id, persistAcrossDimensions, effects
            )
        ))
    }
}



fun ServerPlayer.sendSound(
    sound: SoundEvent,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    pos: Vec3 = position(),
    seed: Long = level().random.nextLong()
) = sendSound(Holder.direct(sound), volume, pitch, source, pos, seed)

fun ServerPlayer.sendSound(
    sound: Holder<SoundEvent>,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: SoundSource = SoundSource.MASTER,
    pos: Vec3 = position(),
    seed: Long = level().random.nextLong()
) = connection.send(ClientboundSoundPacket(sound, source, pos.x, pos.y, pos.z, volume, pitch, seed))
