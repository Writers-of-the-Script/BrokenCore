package net.thebrokenscript.brokencore.api.media.sound.fx.filter

import net.thebrokenscript.brokencore.api.dsl.float
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffectType
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.EXTEfx
import java.nio.ByteBuffer

class BandpassFilterEffect : ALFilterEffect() {
    override val type = AudioEffectType.BAND_PASS
    override val alId = EXTEfx.AL_FILTER_BANDPASS
    override val id = EFFECT_ID
    var gainLF by filterPropFloat(
        EXTEfx.AL_BANDPASS_GAINLF,
        EXTEfx.AL_BANDPASS_DEFAULT_GAINLF,
        EXTEfx.AL_BANDPASS_MIN_GAINLF,
        EXTEfx.AL_BANDPASS_MAX_GAINLF
    )
    var gainHF by filterPropFloat(
        EXTEfx.AL_BANDPASS_GAINHF,
        EXTEfx.AL_BANDPASS_DEFAULT_GAINHF,
        EXTEfx.AL_BANDPASS_MIN_GAINHF,
        EXTEfx.AL_BANDPASS_MAX_GAINHF
    )
    companion object {
        val EFFECT_ID = BrokenCore.id("bandpass")
        val CONVERTER = ByteArrayConverter( 12,
            {
                val buf = ByteBuffer.allocate(12)
                buf.putFloat(it.gainHF)
                buf.putFloat(it.gainLF)
                buf.putFloat(it.gain)
                buf.array()
            }
        ) {
            val effect = BandpassFilterEffect()
            effect.gainLF = it.float(0)
            effect.gainHF = it.float(4)
            effect.gain = it.float(8)
            effect
        }
    }
}