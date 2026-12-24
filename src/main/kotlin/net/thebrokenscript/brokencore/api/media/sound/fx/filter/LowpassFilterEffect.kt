package net.thebrokenscript.brokencore.api.media.sound.fx.filter

import net.thebrokenscript.brokencore.api.dsl.float
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffectType
import net.thebrokenscript.brokencore.api.media.sound.fx.DistortionEffect
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.EXTEfx
import java.nio.ByteBuffer

class LowpassFilterEffect : ALFilterEffect() {
    override val type = AudioEffectType.LOW_PASS
    override val alId = EXTEfx.AL_FILTER_LOWPASS
    override val id = EFFECT_ID
    var gainHF by filterPropFloat(
        EXTEfx.AL_LOWPASS_GAINHF,
        EXTEfx.AL_LOWPASS_DEFAULT_GAINHF,
        EXTEfx.AL_LOWPASS_MIN_GAINHF,
        EXTEfx.AL_LOWPASS_MAX_GAINHF
    )
    companion object {
        val EFFECT_ID = BrokenCore.id("lowpass")

        val CONVERTER = ByteArrayConverter( 8,
            {
                val buf = ByteBuffer.allocate(8)
                buf.putFloat(it.gainHF)
                buf.putFloat(it.gain)
                buf.array()
            }
        ) {
            val effect = LowpassFilterEffect()
            effect.gainHF = it.float(0)
            effect.gain = it.float(4)
            effect
        }
    }
}