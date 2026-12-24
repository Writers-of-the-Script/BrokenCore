package net.thebrokenscript.brokencore.api.fluids

import com.google.common.collect.ImmutableMap
import com.mojang.blaze3d.shaders.FogShape
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.FogRenderer
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.material.FluidState
import org.joml.Vector3f

open class FluidInfo(
    val sounds: ImmutableMap<FluidSoundAction, SoundEvent>,
    val canConvertToSource: Boolean,
    val stillTexture: ResourceLocation?,
    val flowingTexture: ResourceLocation?,
    val overlayTexture: ResourceLocation?
) {
    open fun canConvertToSource(state: FluidState, reader: LevelReader, pos: BlockPos) = this.canConvertToSource
    open fun getSound(action: FluidSoundAction): SoundEvent? = this.sounds[action]

    open fun getTintColor(): Int {
        return -1
    }

    open fun modifyFogColor(
        camera: Camera,
        partialTick: Float,
        level: ClientLevel,
        renderDistance: Int,
        darkenWorldAmount: Float,
        fluidFogColor: Vector3f
    ): Vector3f {
        return fluidFogColor
    }

    open fun modifyFogRender(
        camera: Camera,
        mode: FogRenderer.FogMode,
        renderDistance: Float,
        partialTick: Float,
        nearDistance: Float,
        farDistance: Float,
        shape: FogShape
    ) {
    }
}