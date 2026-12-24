package net.thebrokenscript.brokencore.api.media.sound.fx

import net.thebrokenscript.brokencore.api.media.sound.fx.filter.BandpassFilterEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.filter.HighpassFilterEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.filter.LowpassFilterEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.reverb.EAXReverbEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.reverb.ReverbEffect
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter

enum class AudioEffectType(val converter: ByteArrayConverter<*>) {
    CHORUS(ChorusEffect.CONVERTER),
    DISTORTION(DistortionEffect.CONVERTER),
    ECHO(EchoEffect.CONVERTER),
    FLANGER(FlangerEffect.CONVERTER),
    EAX_REVERB(EAXReverbEffect.CONVERTER),
    REVERB(ReverbEffect.CONVERTER),
    HIGH_PASS(HighpassFilterEffect.CONVERTER),
    BAND_PASS(BandpassFilterEffect.CONVERTER),
    LOW_PASS(LowpassFilterEffect.CONVERTER);
    val sizeInBytes = converter.sizeInBytes
    fun toBytes(value: AudioEffect<*>): ByteArray = converter.toBytes(value)
    fun fromBytes(value: ByteArray): AudioEffect<*> = converter.fromBytes(value) as AudioEffect<*>

}