package net.thebrokenscript.brokencore.fabric

import com.mojang.datafixers.util.Pair
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.ParticleEngine
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluid
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo
import net.thebrokenscript.brokencore.api.client.shader.ShaderInfo
import net.thebrokenscript.brokencore.api.platform.PlatformRendering
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.fabric.mixin.client.FabricParticleEngineAccessor
import net.thebrokenscript.brokencore.impl.compat.iris.IrisCompat
import net.thebrokenscript.brokencore.impl.compat.iris.IrisPostSetupBackend
import java.util.function.Consumer
import java.util.function.Predicate
import java.util.function.Supplier

@SideOnly(Side.CLIENT)
class PlatformRenderingImpl : PlatformRendering {
    override fun registerShader(shader: ShaderInfo, consumer: Consumer<Supplier<ShaderInstance>>) {
        check(!PlatformRenderingEvents.registeredShaders) { "Shaders were already registered!" }

        PlatformRenderingEvents.shaderQueue += Pair.of(shader, consumer)
    }

    override fun registerIrisTerrainShader(
        shader: IrisTerrainShaderInfo, consumer: Consumer<Supplier<ShaderInstance>>
    ) {
        check(!PlatformRenderingEvents.registeredShaders) { "Shaders were already registered!" }

        PlatformRenderingEvents.irisTerrainShaderQueue += Pair.of(shader, consumer)
    }

    override fun isCustomShader(shader: ShaderInstance) = PlatformRenderingEvents.customShaders.contains(shader)

    override fun registerChunkRenderType(rt: RenderType) {
        // I don't think Fabric needs me to set the chunk layer IDs...
    }

    override fun setChunkLayerId(rt: RenderType, id: Int) {
        // I don't think Fabric needs me to set the chunk layer IDs...
    }

    override fun getChunkLayerId(rt: RenderType): Int = 0 // fabric doesn't have it?

    override fun getBlockStateRenderTypes(
        level: ClientLevel, blockState: BlockState, pos: BlockPos
    ): List<RenderType> {
        return listOf(ItemBlockRenderTypes.getChunkRenderType(blockState))
    }

    override fun registerFluid(fluid: Fluid) {
        BlockRenderLayerMap.INSTANCE.putFluid(fluid, RenderType.translucent())
    }

    override fun particleProvider(engine: ParticleEngine, type: ParticleType<*>): ParticleProvider<*>? =
        (engine as FabricParticleEngineAccessor).`bc$getProviders`()[BuiltInRegistries.PARTICLE_TYPE.getId(type)]

    override fun renderParticles(
        particleEngine: ParticleEngine,
        lightTexture: LightTexture,
        camera: Camera,
        partialTick: Float,
        frustum: Frustum?,
        renderTypePredicate: Predicate<ParticleRenderType>
    ) {
        particleEngine.render(lightTexture, camera, partialTick)
    }
}

@SideOnly(Side.CLIENT)
object PlatformRenderingEvents {
    internal val shaderQueue = mutableListOf<Pair<ShaderInfo, Consumer<Supplier<ShaderInstance>>>>()
    internal val irisTerrainShaderQueue =
        mutableListOf<Pair<IrisTerrainShaderInfo, Consumer<Supplier<ShaderInstance>>>>()
    internal var registeredShaders = false
    internal val customShaders = mutableSetOf<ShaderInstance>()

    fun init() {
        CoreShaderRegistrationCallback.EVENT.register { ev ->
            registeredShaders = true
            customShaders.clear()

            for (item in shaderQueue) {
                ev.register(item.first.name, item.first.vertexFormat) {
                    customShaders.add(it)
                    item.second.accept { it }
                }
            }

            for (item in irisTerrainShaderQueue) {
                ev.register(item.first.name, item.first.vertexFormat) {
                    customShaders.add(it)
                    item.second.accept(IrisPostSetupBackend.instance.mapSupplier(item.first) { it })
                }
                IrisCompat.terrainShaders.add(item.first)
            }
        }
    }
}
