package net.thebrokenscript.brokencore.api.mixinterfaces

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect

@Suppress("FunctionName")
interface AudioChannelExt {
    fun `bc$addEffect`(effect: AudioEffect<*>)
    fun `bc$removeEffect`(effect: ResourceLocation)
    fun `bc$hasEffect`(effect: ResourceLocation): Boolean
    fun `bc$getEffects`(): List<AudioEffect<*>>
}
