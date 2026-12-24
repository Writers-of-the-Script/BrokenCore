package net.thebrokenscript.brokencore.api.platform

import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.ParticleEngine
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluid
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo
import net.thebrokenscript.brokencore.api.client.shader.ShaderInfo
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import java.util.*
import java.util.function.Consumer
import java.util.function.Predicate
import java.util.function.Supplier

interface PlatformRendering {
    fun registerShader(shader: ShaderInfo, consumer: Consumer<Supplier<ShaderInstance>>)
    fun registerIrisTerrainShader(shader: IrisTerrainShaderInfo, consumer: Consumer<Supplier<ShaderInstance>>)
    fun isCustomShader(shader: ShaderInstance): Boolean
    fun registerChunkRenderType(rt: RenderType)
    fun setChunkLayerId(rt: RenderType, id: Int)
    fun getChunkLayerId(rt: RenderType): Int
    fun getBlockStateRenderTypes(level: ClientLevel, blockState: BlockState, pos: BlockPos): List<RenderType>
    fun registerFluid(fluid: Fluid)

    fun particleProvider(engine: ParticleEngine, type: ParticleType<*>): ParticleProvider<*>?

    fun renderParticles(
        particleEngine: ParticleEngine,
        lightTexture: LightTexture,
        camera: Camera,
        partialTick: Float,
        frustum: Frustum?,
        renderTypePredicate: Predicate<ParticleRenderType>
    )

    @ForceRuntimeInit
    companion object : PlatformRendering by ServiceLoader.load(PlatformRendering::class.java).first()
}