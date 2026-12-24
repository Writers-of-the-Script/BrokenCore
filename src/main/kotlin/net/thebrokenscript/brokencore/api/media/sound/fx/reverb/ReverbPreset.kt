package net.thebrokenscript.brokencore.api.media.sound.fx.reverb

import net.thebrokenscript.brokencore.api.media.sound.AudioEffects

class ReverbPreset(
    val density: Float,
    val diffusion: Float,
    val gain: Float,
    val gainHf: Float,
    val gainLf: Float,
    val decayTime: Float,
    val decayHfRatio: Float,
    val decayLfRatio: Float,
    val reflectionsGain: Float,
    val reflectionsDelay: Float,
    val reflectionsPan: FloatArray,
    val lateGain: Float,
    val lateDelay: Float,
    val latePan: FloatArray,
    val echoTime: Float,
    val echoDepth: Float,
    val modulationTime: Float,
    val modulationDepth: Float,
    val airAbsorptionGainHf: Float,
    val hfReference: Float,
    val lfReference: Float,
    val roomRolloffFactor: Float,
    val decayHfLimit: Int
) {
    fun apply(fx: EAXReverbEffect) {
        fx.density = density
        fx.diffusion = diffusion
        fx.gain = gain
        fx.gainHf = gainHf
        fx.gainLf = gainLf
        fx.decayTime = decayTime
        fx.decayHfRatio = decayHfRatio
        fx.decayLfRatio = decayLfRatio
        fx.reflectionsGain = reflectionsGain
        fx.reflectionsDelay = reflectionsDelay
        fx.reflectionsPan = reflectionsPan
        fx.lateGain = lateGain
        fx.lateDelay = lateDelay
        fx.latePan = latePan
        fx.echoTime = echoTime
        fx.echoDepth = echoDepth
        fx.modulationTime = modulationTime
        fx.modulationDepth = modulationDepth
        fx.airAbsorptionGainHf = airAbsorptionGainHf
        fx.hfReference = hfReference
        fx.lfReference = lfReference
        fx.roomRolloffFactor = roomRolloffFactor
        fx.decayHfLimit = decayHfLimit
    }

    fun apply(fx: ReverbEffect) {
        fx.density = density
        fx.diffusion = diffusion
        fx.gain = gain
        fx.gainHf = gainHf
        fx.decayTime = decayTime
        fx.decayHfRatio = decayHfRatio
        fx.reflectionsGain = reflectionsGain
        fx.reflectionsDelay = reflectionsDelay
        fx.lateGain = lateGain
        fx.lateDelay = lateDelay
        fx.airAbsorptionGainHf = airAbsorptionGainHf
        fx.roomRolloffFactor = roomRolloffFactor
        fx.decayHfLimit = decayHfLimit
    }

    fun create(filterCb: (ReverbEffect.() -> Unit) = {}) = AudioEffects.REVERB.create(this::apply, filterCb)
    fun createEAX(filterCb: (EAXReverbEffect.() -> Unit) = {}) = AudioEffects.EAX_REVERB.create(this::apply, filterCb)
}
