package net.thebrokenscript.brokencore.api.media.sound.fx

import com.mojang.blaze3d.audio.Channel
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.float
import net.thebrokenscript.brokencore.api.dsl.int
import net.thebrokenscript.brokencore.api.media.sound.FancyAudio
import net.thebrokenscript.brokencore.api.media.sound.checkALError
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.api.util.enums.EnumInt
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.EXTEfx
import java.nio.ByteBuffer

class FlangerEffect : AudioEffect<FlangerEffect>() {
    override val id: ResourceLocation = EFFECT_ID
    override val type = AudioEffectType.FLANGER

    var waveform by fxPropEnum(EXTEfx.AL_FLANGER_WAVEFORM, Waveform.Triangle)

    var phase by fxPropInt(
        EXTEfx.AL_FLANGER_PHASE,
        EXTEfx.AL_FLANGER_DEFAULT_PHASE,
        EXTEfx.AL_FLANGER_MIN_PHASE,
        EXTEfx.AL_FLANGER_MAX_PHASE
    )

    var rate by fxPropFloat(
        EXTEfx.AL_FLANGER_RATE,
        EXTEfx.AL_FLANGER_DEFAULT_RATE,
        EXTEfx.AL_FLANGER_MIN_RATE,
        EXTEfx.AL_FLANGER_MAX_RATE
    )

    var depth by fxPropFloat(
        EXTEfx.AL_FLANGER_DEPTH,
        EXTEfx.AL_FLANGER_DEFAULT_DEPTH,
        EXTEfx.AL_FLANGER_MIN_DEPTH,
        EXTEfx.AL_FLANGER_MAX_DEPTH
    )

    var feedback by fxPropFloat(
        EXTEfx.AL_FLANGER_FEEDBACK,
        EXTEfx.AL_FLANGER_DEFAULT_FEEDBACK,
        EXTEfx.AL_FLANGER_MIN_FEEDBACK,
        EXTEfx.AL_FLANGER_MAX_FEEDBACK
    )

    var delay by fxPropFloat(
        EXTEfx.AL_FLANGER_DELAY,
        EXTEfx.AL_FLANGER_DEFAULT_DELAY,
        EXTEfx.AL_FLANGER_MIN_DELAY,
        EXTEfx.AL_FLANGER_MAX_DELAY
    )

    override fun setup(chan: Channel) {
        if (!FancyAudio.HAS_EFX || !isSetup) return

        EXTEfx.alEffecti(effectId, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_CHORUS)
        checkALError()
    }

    enum class Waveform(override val value: Int) : EnumInt {
        Sinusoid(0), Triangle(1),
    }

    companion object {
        val EFFECT_ID = BrokenCore.id("flanger")
        val CONVERTER = ByteArrayConverter( 21,
            {
                val buf = ByteBuffer.allocate(21)
                buf.put(if (it.waveform == Waveform.Triangle) 1 else 0)
                buf.putInt(it.phase)
                buf.putFloat(it.rate)
                buf.putFloat(it.depth)
                buf.putFloat(it.feedback)
                buf.putFloat(it.delay)
                buf.array()
            }
        ) {
            val effect = FlangerEffect()
            effect.waveform = Waveform.entries[it[0].toInt()]
            effect.phase = it.int(1)
            effect.rate = it.float(5)
            effect.depth = it.float(9)
            effect.feedback = it.float(13)
            effect.delay = it.float(17)
            effect
        }
    }
}