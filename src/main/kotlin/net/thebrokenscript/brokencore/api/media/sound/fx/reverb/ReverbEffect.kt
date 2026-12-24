package net.thebrokenscript.brokencore.api.media.sound.fx.reverb

import com.mojang.blaze3d.audio.Channel
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.float
import net.thebrokenscript.brokencore.api.dsl.int
import net.thebrokenscript.brokencore.api.media.sound.FancyAudio
import net.thebrokenscript.brokencore.api.media.sound.checkALError
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffectType
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.AL11
import org.lwjgl.openal.EXTEfx
import java.nio.ByteBuffer

/**
 * The audio reverb effect, using [EXTEfx.AL_EFFECT_REVERB].
 */
class ReverbEffect : AudioEffect<ReverbEffect>() {
    override val id: ResourceLocation = EFFECT_ID
    override val type = AudioEffectType.REVERB

    var density by fxPropFloat(EXTEfx.AL_REVERB_DENSITY, 1f, 0f, 1f)
    var diffusion by fxPropFloat(EXTEfx.AL_REVERB_DIFFUSION, 1f, 0f, 1f)
    var gain by fxPropFloat(EXTEfx.AL_REVERB_GAIN, 0.32f, 0f, 1f)
    var gainHf by fxPropFloat(EXTEfx.AL_REVERB_GAINHF, 0.89f, 0f, 1f)
    var decayTime by fxPropFloat(EXTEfx.AL_REVERB_DECAY_TIME, 1.49f, 0.1f, 20f)
    var decayHfRatio by fxPropFloat(EXTEfx.AL_REVERB_DECAY_HFRATIO, 0.83f, 0.1f, 2f)
    var reflectionsGain by fxPropFloat(EXTEfx.AL_REVERB_REFLECTIONS_GAIN, 0.05f, 0f, 3.16f)
    var reflectionsDelay by fxPropFloat(EXTEfx.AL_REVERB_REFLECTIONS_DELAY, 0.007f, 0f, 0.3f)
    var lateGain by fxPropFloat(EXTEfx.AL_REVERB_LATE_REVERB_GAIN, 1.26f, 0f, 10f)
    var lateDelay by fxPropFloat(EXTEfx.AL_REVERB_LATE_REVERB_DELAY, 0.011f, 0f, 0.1f)
    var airAbsorptionGainHf by fxPropFloat(EXTEfx.AL_REVERB_AIR_ABSORPTION_GAINHF, 0.994f, 0.892f, 1f)
    var roomRolloffFactor by fxPropFloat(EXTEfx.AL_REVERB_ROOM_ROLLOFF_FACTOR, 0f, 0f, 10f)
    var decayHfLimit by fxPropInt(EXTEfx.AL_REVERB_DECAY_HFLIMIT, AL11.AL_TRUE, AL11.AL_FALSE, AL11.AL_TRUE)

    override fun setup(chan: Channel) {
        if (!FancyAudio.HAS_EFX || !isSetup) return

        EXTEfx.alEffecti(effectId, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_REVERB)
        checkALError()
    }

    companion object {
        val EFFECT_ID = BrokenCore.id("reverb")
        val CONVERTER = ByteArrayConverter( 52,
            {
                val buf = ByteBuffer.allocate(52)
                buf.putFloat(it.density)
                buf.putFloat(it.diffusion)
                buf.putFloat(it.gain)
                buf.putFloat(it.gainHf)
                buf.putFloat(it.decayTime)
                buf.putFloat(it.decayHfRatio)
                buf.putFloat(it.reflectionsGain)
                buf.putFloat(it.reflectionsDelay)
                buf.putFloat(it.lateGain)
                buf.putFloat(it.lateDelay)
                buf.putFloat(it.airAbsorptionGainHf)
                buf.putFloat(it.roomRolloffFactor)
                buf.putInt(it.decayHfLimit)
                buf.array()
            }
        ) {
            val effect = ReverbEffect()
            effect.density = it.float(0)
            effect.diffusion = it.float(4)
            effect.gain = it.float(8)
            effect.gainHf = it.float(12)
            effect.decayTime = it.float(16)
            effect.decayHfRatio = it.float(20)
            effect.reflectionsGain = it.float(24)
            effect.reflectionsDelay = it.float(28)
            effect.lateGain = it.float(32)
            effect.lateDelay = it.float(36)
            effect.airAbsorptionGainHf = it.float(40)
            effect.roomRolloffFactor = it.float(44)
            effect.decayHfLimit = it.int(48)
            effect
        }
    }
}