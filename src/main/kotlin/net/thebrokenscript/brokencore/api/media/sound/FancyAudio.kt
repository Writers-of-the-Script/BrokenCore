package net.thebrokenscript.brokencore.api.media.sound

import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import org.lwjgl.openal.AL

/**
 * BrokenCore's awesome sound API.
 *
 * This can play sounds like normal, but enables crazy effects and adjustments,
 * as well as custom behavior via extending the [FancySoundInstance] class.
 *
 * It allows for real-time adjustments like volume, pitch, and position dilation,
 * as well as real-time effects like reverb and speed-independent pitch adjustment,
 * all able to be modified for individual sounds while they are playing.
 *
 * Do note that this API is designed to be client-side and does not have a
 * server-side component (yet). For now, you'll have to implement your own packets.
 */
@SideOnly(Side.CLIENT)
object FancyAudio {
    /**
     * Whether OpenAL EFX is currently available.
     * If this is not available, effects will be disabled.
     */
    val HAS_EFX get() = AL.getCapabilities().ALC_EXT_EFX

    /**
     * The [RandomSource] that [FancySoundInstance]s will use.
     */
    val RANDOM: RandomSource = RandomSource.create()

    /**
     * Play a sound, and return the [FancySoundInstance] that was created.
     */
    fun play(
        sound: SoundEvent,
        source: SoundSource = SoundSource.MASTER,
        x: Double, y: Double, z: Double,
        volume: Float = 1f,
        pitch: Float = 1f,
        looping: Boolean = false,
        random: RandomSource = RANDOM,
        persistAcrossDimensions: Boolean = false,
    ): FancySoundInstance = FancySoundInstance(
        sound, source, volume, pitch, looping, random, x, y, z, persistAcrossDimensions = persistAcrossDimensions
    ).also { MC.soundManager.play(it) }

    /**
     * Play a sound, and return the [FancySoundInstance] that was created.
     */
    fun play(
        sound: SoundEvent,
        source: SoundSource = SoundSource.MASTER,
        volume: Float = 1f,
        pitch: Float = 1f,
        looping: Boolean = false,
        random: RandomSource = RANDOM,
        persistAcrossDimensions: Boolean = false,
    ): FancySoundInstance = FancySoundInstance(
        sound, source, volume, pitch, looping, random, persistAcrossDimensions = persistAcrossDimensions
    ).also { MC.soundManager.play(it) }

    /**
     * Play a sound, and return the [FancyEntitySoundInstance] that was created.
     */
    fun play(
        sound: SoundEvent,
        source: SoundSource = SoundSource.MASTER,
        volume: Float = 1f,
        pitch: Float = 1f,
        looping: Boolean = false,
        random: RandomSource = RANDOM,
        entity: Entity,
        persistAcrossDimensions: Boolean = false,
    ): FancyEntitySoundInstance = FancyEntitySoundInstance(
        sound, source, volume, pitch, entity, looping, random, persistAcrossDimensions = persistAcrossDimensions
    ).also { MC.soundManager.play(it) }

    fun isPlaying(instance: FancySoundInstance) = MC.soundManager.isActive(instance)

    /**
     * Stop a sound.
     */
    fun stop(instance: FancySoundInstance) = MC.soundManager.stop(instance)

    /**
     * Stop entity sound.
     */
    fun stop(instance: FancyEntitySoundInstance) = MC.soundManager.stop(instance)

    /**
     * Stop positioned sound.
     */
    fun stop(instance: FancyPositionedSoundInstance) = MC.soundManager.stop(instance)

    /**
     * Stop all sounds of a SoundEvent.
     */
    fun stop(sound: SoundEvent) = MC.soundManager.stop(sound.location, null)
}
