package net.thebrokenscript.brokencore.api.media.sound.fx.filter

import net.thebrokenscript.brokencore.api.dsl.float
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffectType
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.EXTEfx
import java.nio.ByteBuffer

class HighpassFilterEffect : ALFilterEffect() {
    override val type = AudioEffectType.HIGH_PASS
    override val alId = EXTEfx.AL_FILTER_HIGHPASS
    override val id = EFFECT_ID
    var gainLF by filterPropFloat(
        EXTEfx.AL_HIGHPASS_GAINLF,
        EXTEfx.AL_HIGHPASS_DEFAULT_GAINLF,
        EXTEfx.AL_HIGHPASS_MIN_GAINLF,
        EXTEfx.AL_HIGHPASS_MAX_GAINLF
    )

    companion object {
        val EFFECT_ID = BrokenCore.id("highpass")
        val CONVERTER = ByteArrayConverter( 8,
            {
                val buf = ByteBuffer.allocate(8)
                buf.putFloat(it.gainLF)
                buf.putFloat(it.gain)
                buf.array()
            }
        ) {
            val effect = HighpassFilterEffect()
            effect.gainLF = it.float(0)
            effect.gain = it.float(4)
            effect
        }
    }
}