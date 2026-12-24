package net.thebrokenscript.brokencore.api.media.sound.fx

import com.mojang.blaze3d.audio.Channel
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.float
import net.thebrokenscript.brokencore.api.media.sound.FancyAudio
import net.thebrokenscript.brokencore.api.media.sound.checkALError
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.api.util.enums.EnumInt
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.EXTEfx
import java.nio.ByteBuffer

class EchoEffect : AudioEffect<EchoEffect>() {
    override val id: ResourceLocation = EFFECT_ID
    override val type = AudioEffectType.ECHO

    var damping by fxPropFloat(
        EXTEfx.AL_ECHO_DAMPING,
        EXTEfx.AL_ECHO_DEFAULT_DAMPING,
        EXTEfx.AL_ECHO_MIN_DAMPING,
        EXTEfx.AL_ECHO_MAX_DAMPING
    )
    var feedback by fxPropFloat(
        EXTEfx.AL_ECHO_FEEDBACK,
        EXTEfx.AL_ECHO_DEFAULT_FEEDBACK,
        EXTEfx.AL_ECHO_MIN_FEEDBACK,
        EXTEfx.AL_ECHO_MAX_FEEDBACK
    )
    var delay by fxPropFloat(
        EXTEfx.AL_ECHO_DELAY,
        EXTEfx.AL_ECHO_DEFAULT_DELAY,
        EXTEfx.AL_ECHO_MIN_DELAY,
        EXTEfx.AL_ECHO_MAX_DELAY
    )
    var lrDelay by fxPropFloat(
        EXTEfx.AL_ECHO_LRDELAY,
        EXTEfx.AL_ECHO_DEFAULT_LRDELAY,
        EXTEfx.AL_ECHO_MIN_LRDELAY,
        EXTEfx.AL_ECHO_MAX_LRDELAY
    )
    var spread by fxPropFloat(
        EXTEfx.AL_ECHO_SPREAD,
        EXTEfx.AL_ECHO_DEFAULT_SPREAD,
        EXTEfx.AL_ECHO_MIN_SPREAD,
        EXTEfx.AL_ECHO_MAX_SPREAD
    )
    override fun setup(chan: Channel) {
        if (!FancyAudio.HAS_EFX || !isSetup) return

        EXTEfx.alEffecti(effectId, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_ECHO)
        checkALError()
    }

    companion object {
        val EFFECT_ID = BrokenCore.id("echo")
        val CONVERTER = ByteArrayConverter( 20,
            {
                val buf = ByteBuffer.allocate(20)
                buf.putFloat(it.damping)
                buf.putFloat(it.feedback)
                buf.putFloat(it.delay)
                buf.putFloat(it.lrDelay)
                buf.putFloat(it.spread)
                buf.array()
            }
        ) {
            val effect = EchoEffect()
            effect.damping = it.float(0)
            effect.feedback = it.float(4)
            effect.delay = it.float(8)
            effect.lrDelay = it.float(12)
            effect.spread = it.float(16)
            effect
        }
    }
}