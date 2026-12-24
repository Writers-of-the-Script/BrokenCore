package net.thebrokenscript.brokencore.api.media.sound.fx

import com.mojang.blaze3d.audio.Channel
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.float
import net.thebrokenscript.brokencore.api.dsl.int
import net.thebrokenscript.brokencore.api.media.sound.FancyAudio
import net.thebrokenscript.brokencore.api.media.sound.checkALError
import net.thebrokenscript.brokencore.api.media.sound.fx.ChorusEffect.Waveform
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.EXTEfx
import java.nio.ByteBuffer

class DistortionEffect : AudioEffect<DistortionEffect>() {
    override val id: ResourceLocation = EFFECT_ID
    override val type = AudioEffectType.DISTORTION

    var edge by fxPropFloat(
        EXTEfx.AL_DISTORTION_EDGE,
        EXTEfx.AL_DISTORTION_DEFAULT_EDGE,
        EXTEfx.AL_DISTORTION_MIN_EDGE,
        EXTEfx.AL_DISTORTION_MAX_EDGE
    )

    var gain by fxPropFloat(
        EXTEfx.AL_DISTORTION_GAIN,
        EXTEfx.AL_DISTORTION_DEFAULT_GAIN,
        EXTEfx.AL_DISTORTION_MIN_GAIN,
        EXTEfx.AL_DISTORTION_MAX_GAIN
    )

    var lowpassCutoff by fxPropFloat(
        EXTEfx.AL_DISTORTION_LOWPASS_CUTOFF,
        EXTEfx.AL_DISTORTION_DEFAULT_LOWPASS_CUTOFF,
        EXTEfx.AL_DISTORTION_MIN_LOWPASS_CUTOFF,
        EXTEfx.AL_DISTORTION_MAX_LOWPASS_CUTOFF
    )

    var eqCenter by fxPropFloat(
        EXTEfx.AL_DISTORTION_EQCENTER,
        EXTEfx.AL_DISTORTION_DEFAULT_EQCENTER,
        EXTEfx.AL_DISTORTION_MIN_EQCENTER,
        EXTEfx.AL_DISTORTION_MAX_EQCENTER
    )

    var eqBandwidth by fxPropFloat(
        EXTEfx.AL_DISTORTION_EQBANDWIDTH,
        EXTEfx.AL_DISTORTION_DEFAULT_EQBANDWIDTH,
        EXTEfx.AL_DISTORTION_MIN_EQBANDWIDTH,
        EXTEfx.AL_DISTORTION_MAX_EQBANDWIDTH
    )

    override fun setup(chan: Channel) {
        if (!FancyAudio.HAS_EFX || !isSetup) return

        EXTEfx.alEffecti(effectId, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_DISTORTION)
        checkALError()
    }

    companion object {
        val EFFECT_ID = BrokenCore.id("distortion")
        val CONVERTER = ByteArrayConverter( 20,
            {
                val buf = ByteBuffer.allocate(20)
                buf.putFloat(it.edge)
                buf.putFloat(it.gain)
                buf.putFloat(it.lowpassCutoff)
                buf.putFloat(it.eqCenter)
                buf.putFloat(it.eqBandwidth)
                buf.array()
            }
        ) {
            val effect = DistortionEffect()
            effect.edge = it.float(0)
            effect.gain = it.float(4)
            effect.lowpassCutoff = it.float(8)
            effect.eqCenter = it.float(12)
            effect.eqBandwidth = it.float(16)
            effect
        }
    }
}