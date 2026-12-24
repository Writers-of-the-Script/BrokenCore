package net.thebrokenscript.brokencore.api.media.sound.fx

import com.mojang.blaze3d.audio.Channel
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.media.sound.FancyAudio
import net.thebrokenscript.brokencore.api.media.sound.checkALError
import net.thebrokenscript.brokencore.api.media.sound.source
import net.thebrokenscript.brokencore.api.util.enums.EnumInt
import net.thebrokenscript.brokencore.api.util.enums.EnumIntCache
import org.lwjgl.openal.AL11
import org.lwjgl.openal.EXTEfx

/**
 * An OpenAL-based audio effect that can be attached to a [Channel].
 *
 * This will set up an auxiliary slot, effect instance, and filter automatically to control the effect.
 */
@Suppress("SameParameterValue", "unused")
abstract class AudioEffect<T> {
    /**
     * The ID of the auxiliary effect slot associated with this effect.
     */
    protected var auxSlot = -1

    /**
     * The ID of the effect instance in OpenAL associated with this effect.
     */
    protected var effectId = -1

    /**
     * The ID of the filter instance in OpenAL associated with this effect.
     */
    protected var filterId = -1

    /**
     * A list of connected channels to this effect.
     */
    protected var connected = mutableListOf<Int>()

    /**
     * The wet level of the effect. From 0f to 1f.
     *
     * Internally, this just manipulates [EXTEfx.AL_EFFECTSLOT_GAIN].
     */
    var wetLevel by fxSlotPropFloat(EXTEfx.AL_EFFECTSLOT_GAIN)

    var callbacks = mutableListOf<T.() -> Unit>()
    var filterCallbacks = mutableListOf<T.() -> Unit>()

    /**
     * The ID of the effect.
     */
    abstract val id: ResourceLocation

    /**
     * The type of effect.
     */
    abstract val type: AudioEffectType


    /**
     * Set up the effect. Usually this entails calling [EXTEfx.alEffecti] for your [EXTEfx.AL_EFFECT_TYPE].
     */
    protected abstract fun setup(chan: Channel)

    /**
     * Add any additional parameters/settings to the filter.
     */
    protected open fun setupFilter(chan: Channel) {}

    /**
     * Whether the effect is set up and ready to be used.
     */
    protected val isSetup get() = auxSlot != -1 && effectId != -1 && filterId != -1

    /**
     * Create the effect's internal state in OpenAL and set initial parameters.
     */
    @Suppress("UNCHECKED_CAST")
    open fun create(chan: Channel) {
        if (!FancyAudio.HAS_EFX || isSetup) return

        val slot = IntArray(1)
        val effect = IntArray(1)
        val filter = IntArray(1)

        EXTEfx.alGenAuxiliaryEffectSlots(slot)
        checkALError()
        EXTEfx.alGenEffects(effect)
        checkALError()
        EXTEfx.alGenFilters(filter)
        checkALError()

        auxSlot = slot[0]
        effectId = effect[0]
        filterId = filter[0]

        setup(chan)
        callbacks.forEach { (this@AudioEffect as T).it() }

        EXTEfx.alFilteri(filterId, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_NULL)
        checkALError()

        setupFilter(chan)
        filterCallbacks.forEach { (this@AudioEffect as T).it() }

        EXTEfx.alAuxiliaryEffectSloti(auxSlot, EXTEfx.AL_EFFECTSLOT_EFFECT, effectId)
        checkALError()
    }

    /**
     * Connect the effect to a channel.
     */
    open fun connect(chan: Channel) {
        if (!FancyAudio.HAS_EFX || !isSetup || connected.contains(chan.source)) return

//        AL11.alSource3i(chan.source, EXTEfx.AL_AUXILIARY_SEND_FILTER, auxSlot, AL11.AL_NONE, filterId)
        AL11.alSource3i(chan.source, EXTEfx.AL_AUXILIARY_SEND_FILTER, auxSlot, AL11.AL_NONE, EXTEfx.AL_FILTER_NULL)
        connected += chan.source
    }

    /**
     * Destroy the effect's state and free all resources.
     */
    open fun destroy() {
        if (!FancyAudio.HAS_EFX) return

        if (auxSlot != -1) {
            EXTEfx.alAuxiliaryEffectSloti(auxSlot, EXTEfx.AL_EFFECTSLOT_EFFECT, EXTEfx.AL_EFFECT_NULL)
            EXTEfx.alDeleteAuxiliaryEffectSlots(auxSlot)
        }

        if (effectId != -1) EXTEfx.alDeleteEffects(effectId)
        if (filterId != -1) EXTEfx.alDeleteFilters(filterId)
    }

    /**
     * Tick the effect.
     */
    open fun tick() {}

    /**
     * Delegate a float property for the auxiliary effect slot to OpenAL.
     */
    protected fun fxSlotPropFloat(prop: Int, default: Float = -1f) =
        PropDelegate(EXTEfx::alGetAuxiliaryEffectSlotf, EXTEfx::alAuxiliaryEffectSlotf, ::auxSlot, prop, default)

    /**
     * Delegate a float property for the auxiliary effect slot to OpenAL.
     */
    protected fun fxSlotPropFloat(prop: Int, default: Float = -1f, min: Float, max: Float) = PropDelegate(
        EXTEfx::alGetAuxiliaryEffectSlotf,
        EXTEfx::alAuxiliaryEffectSlotf,
        ::auxSlot,
        prop,
        default,
        validator = { it in min..max })

    /**
     * Delegate an int property for the auxiliary effect slot to OpenAL.
     */
    protected fun fxSlotPropInt(prop: Int, default: Int = -1) =
        PropDelegate(EXTEfx::alGetAuxiliaryEffectSloti, EXTEfx::alAuxiliaryEffectSloti, ::auxSlot, prop, default)

    /**
     * Delegate an int property for the auxiliary effect slot to OpenAL.
     */
    protected fun fxSlotPropInt(prop: Int, default: Int = -1, min: Int, max: Int) = PropDelegate(
        EXTEfx::alGetAuxiliaryEffectSloti,
        EXTEfx::alAuxiliaryEffectSloti,
        ::auxSlot,
        prop,
        default,
        validator = { it in min..max })

    /**
     * Delegate a float property for the effect to OpenAL.
     */
    protected fun fxPropFloat(prop: Int, default: Float = -1f) =
        PropDelegate(EXTEfx::alGetEffectf, EXTEfx::alEffectf, ::effectId, prop, default)

    /**
     * Delegate a float property for the effect to OpenAL.
     */
    protected fun fxPropFloat(prop: Int, default: Float = -1f, min: Float, max: Float) =
        PropDelegate(EXTEfx::alGetEffectf, EXTEfx::alEffectf, ::effectId, prop, default, validator = {
            it in min..max
        })

    /**
     * Delegate a float3 property for the effect to OpenAL.
     */
    protected fun fxPropFloat3(prop: Int, default: FloatArray = floatArrayOf(0f, 0f, 0f)) = PropDelegate(
        { id, prop ->
            val arr = FloatArray(3)
            EXTEfx.alGetEffectfv(id, prop, arr)
            arr
        }, EXTEfx::alEffectfv, ::effectId, prop, default
    )

    /**
     * Delegate an int property for the effect to OpenAL.
     */
    protected fun fxPropInt(prop: Int, default: Int = -1) =
        PropDelegate(EXTEfx::alGetEffecti, EXTEfx::alEffecti, ::effectId, prop, default)

    /**
     * Delegate an int property for the effect to OpenAL.
     */
    protected inline fun <reified T> fxPropEnum(
        prop: Int, default: T = enumValues<T>().first()
    ) where T : Enum<T>, T : EnumInt = PropDelegate({ id, prop ->
        EnumIntCache.get(T::class)[EXTEfx.alGetEffecti(id, prop)]
    }, { id, prop, value ->
        if (value == null) return@PropDelegate
        EXTEfx.alEffecti(id, prop, value.value)
    }, ::effectId, prop, default)

    /**
     * Delegate an int property for the effect to OpenAL.
     */
    protected fun fxPropInt(prop: Int, default: Int = -1, min: Int, max: Int) = PropDelegate(
        EXTEfx::alGetEffecti, EXTEfx::alEffecti, ::effectId, prop, default, validator = { it in min..max })

    /**
     * Delegate a float property for the filter to OpenAL.
     */
    protected fun filterPropFloat(prop: Int, default: Float = -1f) =
        PropDelegate(EXTEfx::alGetFilterf, EXTEfx::alFilterf, ::filterId, prop, default)

    /**
     * Delegate a float property for the filter to OpenAL.
     */
    protected fun filterPropFloat(prop: Int, default: Float = -1f, min: Float, max: Float) = PropDelegate(
        EXTEfx::alGetFilterf, EXTEfx::alFilterf, ::filterId, prop, default, validator = { it in min..max })

    /**
     * Delegate an int property for the filter to OpenAL.
     */
    protected fun filterPropInt(prop: Int, default: Int = -1) =
        PropDelegate(EXTEfx::alGetFilteri, EXTEfx::alFilteri, ::filterId, prop, default)

    /**
     * Delegate an int property for the filter to OpenAL.
     */
    protected fun filterPropInt(prop: Int, default: Int = -1, min: Int, max: Int) = PropDelegate(
        EXTEfx::alGetFilteri, EXTEfx::alFilteri, ::filterId, prop, default, validator = { it in min..max })
}

