package net.thebrokenscript.brokencore.api.media.sound

import net.thebrokenscript.brokencore.api.media.sound.fx.ChorusEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.DistortionEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.EchoEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.FlangerEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.filter.BandpassFilterEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.filter.HighpassFilterEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.filter.LowpassFilterEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.reverb.EAXReverbEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.reverb.ReverbEffect
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

/**
 * Audio effects available for use with a [FancySoundInstance].
 *
 * WARNING: This may change to be a proper registry in the future, however, for now, it is not.
 */
@SideOnly(Side.CLIENT)
object AudioEffects {
    /**
     * The audio reverb effect. Applies a reverb filter to the sound.
     */
    @JvmField
    val REVERB = AudioEffectHolder(ReverbEffect.EFFECT_ID, ::ReverbEffect)

    /**
     * The EAX audio reverb effect. Applies a reverb filter to the sound.
     */
    @JvmField
    val EAX_REVERB = AudioEffectHolder(EAXReverbEffect.EFFECT_ID, ::EAXReverbEffect)

    @JvmField
    val CHORUS = AudioEffectHolder(ChorusEffect.EFFECT_ID, ::ChorusEffect)

    @JvmField
    val FLANGER = AudioEffectHolder(FlangerEffect.EFFECT_ID, ::FlangerEffect)

    @JvmField
    val ECHO = AudioEffectHolder(EchoEffect.EFFECT_ID, ::EchoEffect)

    @JvmField
    val BANDPASS = AudioEffectHolder(BandpassFilterEffect.EFFECT_ID, ::BandpassFilterEffect)

    @JvmField
    val HIGHPASS = AudioEffectHolder(HighpassFilterEffect.EFFECT_ID, ::HighpassFilterEffect)

    @JvmField
    val LOWPASS = AudioEffectHolder(LowpassFilterEffect.EFFECT_ID, ::LowpassFilterEffect)

    @JvmField
    val DISTORTION = AudioEffectHolder(DistortionEffect.EFFECT_ID, ::DistortionEffect)
}
