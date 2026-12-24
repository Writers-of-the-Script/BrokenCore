package net.thebrokenscript.brokencore.api.registry.builders

import com.google.common.collect.ImmutableMap
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.thebrokenscript.brokencore.api.fluids.FluidInfo
import net.thebrokenscript.brokencore.api.fluids.FluidSoundAction

class FluidInfoBuilder<I : FluidInfo>(
    private val ctor: (
        sounds: ImmutableMap<FluidSoundAction, SoundEvent>,
        canConvertToSource: Boolean,
        stillTexture: ResourceLocation?,
        flowingTexture: ResourceLocation?,
        overlayTexture: ResourceLocation?
    ) -> I
) {
    val sounds: MutableMap<FluidSoundAction, SoundEvent> = mutableMapOf()

    var canConvertToSource: Boolean = false
    var stillTexture: ResourceLocation? = null
    var flowingTexture: ResourceLocation? = null
    var overlayTexture: ResourceLocation? = null

    fun build(): I = ctor(ImmutableMap.copyOf(sounds), canConvertToSource, stillTexture, flowingTexture, overlayTexture)
}
