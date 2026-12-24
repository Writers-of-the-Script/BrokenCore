package net.thebrokenscript.brokencore.api.media.sound

import com.mojang.blaze3d.audio.Channel
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.sounds.ChannelAccess
import net.minecraft.client.sounds.SoundEngine
import net.minecraft.client.sounds.SoundManager
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.mixinterfaces.AudioChannelExt
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect
import net.thebrokenscript.brokencore.impl.mixin.client.features.sounds.ChannelAccessor
import net.thebrokenscript.brokencore.impl.mixin.client.features.sounds.SoundEngineAccessor
import net.thebrokenscript.brokencore.impl.mixin.client.features.sounds.SoundManagerAccessor

val SoundManager.engine: SoundEngine get() = (this as SoundManagerAccessor).`bc$getSoundEngine`()
val SoundEngine.instanceToChannel: Map<SoundInstance, ChannelAccess.ChannelHandle> get() = (this as SoundEngineAccessor).`bc$getInstanceToChannel`()
val Channel.source get() = (this as ChannelAccessor).`bc$getSource`()

val Channel.effects get() = (this as AudioChannelExt).`bc$getEffects`()
fun Channel.addEffect(effect: AudioEffect<*>) = (this as AudioChannelExt).`bc$addEffect`(effect)
fun Channel.removeEffect(effect: ResourceLocation) = (this as AudioChannelExt).`bc$removeEffect`(effect)
