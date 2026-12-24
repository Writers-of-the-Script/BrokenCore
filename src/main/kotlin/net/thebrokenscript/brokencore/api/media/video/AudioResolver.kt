package net.thebrokenscript.brokencore.api.media.video

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
object AudioResolver {

    fun get(location: ResourceLocation): SoundEvent? {
        return BuiltInRegistries.SOUND_EVENT.get(location)
    }
}