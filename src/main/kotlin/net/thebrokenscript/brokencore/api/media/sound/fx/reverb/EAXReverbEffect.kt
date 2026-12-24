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
 * The audio reverb effect, using [EXTEfx.AL_EFFECT_EAXREVERB].
 */
class EAXReverbEffect : AudioEffect<EAXReverbEffect>() {
    override val id: ResourceLocation = EFFECT_ID
    override val type = AudioEffectType.EAX_REVERB

    var density by fxPropFloat(EXTEfx.AL_EAXREVERB_DENSITY, 1f, 0f, 1f)
    var diffusion by fxPropFloat(EXTEfx.AL_EAXREVERB_DIFFUSION, 1f, 0f, 1f)
    var gain by fxPropFloat(EXTEfx.AL_EAXREVERB_GAIN, 0.32f, 0f, 1f)
    var gainHf by fxPropFloat(EXTEfx.AL_EAXREVERB_GAINHF, 0.89f, 0f, 1f)
    var gainLf by fxPropFloat(EXTEfx.AL_EAXREVERB_GAINLF, 1f, 0f, 1f)
    var decayTime by fxPropFloat(EXTEfx.AL_EAXREVERB_DECAY_TIME, 1.49f, 0.1f, 20f)
    var decayHfRatio by fxPropFloat(EXTEfx.AL_EAXREVERB_DECAY_HFRATIO, 0.83f, 0.1f, 2f)
    var decayLfRatio by fxPropFloat(EXTEfx.AL_EAXREVERB_DECAY_LFRATIO, 1f, 0.1f, 2f)
    var reflectionsGain by fxPropFloat(EXTEfx.AL_EAXREVERB_REFLECTIONS_GAIN, 0.05f, 0f, 3.16f)
    var reflectionsDelay by fxPropFloat(EXTEfx.AL_EAXREVERB_REFLECTIONS_DELAY, 0.007f, 0f, 0.3f)
    var reflectionsPan by fxPropFloat3(EXTEfx.AL_EAXREVERB_REFLECTIONS_PAN, floatArrayOf(0f, 0f, 0f))
    var lateGain by fxPropFloat(EXTEfx.AL_EAXREVERB_LATE_REVERB_GAIN, 1.26f, 0f, 10f)
    var lateDelay by fxPropFloat(EXTEfx.AL_EAXREVERB_LATE_REVERB_DELAY, 0.011f, 0f, 1f)
    var latePan by fxPropFloat3(EXTEfx.AL_EAXREVERB_LATE_REVERB_PAN, floatArrayOf(0f, 0f, 0f))
    var echoTime by fxPropFloat(EXTEfx.AL_EAXREVERB_ECHO_TIME, 0.25f, 0.075f, 0.25f)
    var echoDepth by fxPropFloat(EXTEfx.AL_EAXREVERB_ECHO_DEPTH, 0f, 0f, 1f)
    var modulationTime by fxPropFloat(EXTEfx.AL_EAXREVERB_MODULATION_TIME, 0.25f, 0.04f, 4f)
    var modulationDepth by fxPropFloat(EXTEfx.AL_EAXREVERB_MODULATION_DEPTH, 0f, 0f, 1f)
    var airAbsorptionGainHf by fxPropFloat(EXTEfx.AL_EAXREVERB_AIR_ABSORPTION_GAINHF, 0.994f, 0.892f, 1f)
    var hfReference by fxPropFloat(EXTEfx.AL_EAXREVERB_HFREFERENCE, 5000f, 1000f, 20000f)
    var lfReference by fxPropFloat(EXTEfx.AL_EAXREVERB_LFREFERENCE, 250f, 20f, 1000f)
    var roomRolloffFactor by fxPropFloat(EXTEfx.AL_EAXREVERB_ROOM_ROLLOFF_FACTOR, 0f, 0f, 10f)
    var decayHfLimit by fxPropInt(EXTEfx.AL_EAXREVERB_DECAY_HFLIMIT, AL11.AL_TRUE, AL11.AL_FALSE, AL11.AL_TRUE)

    override fun setup(chan: Channel) {
        if (!FancyAudio.HAS_EFX || !isSetup) return

        EXTEfx.alEffecti(effectId, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_EAXREVERB)
        checkALError()
    }

    companion object {
        val EFFECT_ID = BrokenCore.id("eax_reverb")
        val CONVERTER = ByteArrayConverter( 108,
            {
                val buf = ByteBuffer.allocate(108)
                buf.putFloat(it.density)
                buf.putFloat(it.diffusion)
                buf.putFloat(it.gain)
                buf.putFloat(it.gainHf)
                buf.putFloat(it.gainLf)
                buf.putFloat(it.decayTime)
                buf.putFloat(it.decayHfRatio)
                buf.putFloat(it.decayLfRatio)
                buf.putFloat(it.reflectionsGain)
                buf.putFloat(it.reflectionsDelay)
                val reflections = it.reflectionsPan
                buf.putFloat(reflections[0])
                buf.putFloat(reflections[1])
                buf.putFloat(reflections[2])
                buf.putFloat(it.lateGain)
                buf.putFloat(it.lateDelay)
                val latePan = it.latePan
                buf.putFloat(latePan[0])
                buf.putFloat(latePan[1])
                buf.putFloat(latePan[2])
                buf.putFloat(it.echoTime)
                buf.putFloat(it.echoDepth)
                buf.putFloat(it.modulationTime)
                buf.putFloat(it.modulationDepth)
                buf.putFloat(it.airAbsorptionGainHf)
                buf.putFloat(it.hfReference)
                buf.putFloat(it.lfReference)
                buf.putFloat(it.roomRolloffFactor)
                buf.putInt(it.decayHfLimit)
                buf.array()
            }
        ) {
            val effect = EAXReverbEffect()
            effect.density = it.float(0)
            effect.diffusion = it.float(4)
            effect.gain = it.float(8)
            effect.gainHf = it.float(12)
            effect.gainLf = it.float(16)
            effect.decayTime = it.float(20)
            effect.decayHfRatio = it.float(24)
            effect.decayLfRatio = it.float(28)
            effect.reflectionsGain = it.float(32)
            effect.reflectionsDelay = it.float(36)
            effect.reflectionsPan = floatArrayOf(it.float(40), it.float(44), it.float(48))
            effect.lateGain = it.float(52)
            effect.lateDelay = it.float(56)
            effect.latePan = floatArrayOf(it.float(60), it.float(64), it.float(68))
            effect.echoTime = it.float(72)
            effect.echoDepth = it.float(76)
            effect.modulationTime = it.float(80)
            effect.modulationDepth = it.float(84)
            effect.airAbsorptionGainHf = it.float(88)
            effect.hfReference = it.float(92)
            effect.lfReference = it.float(96)
            effect.roomRolloffFactor = it.float(100)
            effect.decayHfLimit = it.int(104)
            effect
        }
    }
}