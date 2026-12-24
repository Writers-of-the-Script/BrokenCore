package net.thebrokenscript.brokencore.neoforge

import com.mojang.datafixers.util.Pair
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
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
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluid
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterShadersEvent
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo
import net.thebrokenscript.brokencore.api.client.shader.ShaderInfo
import net.thebrokenscript.brokencore.api.platform.PlatformRendering
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.compat.iris.IrisCompat
import net.thebrokenscript.brokencore.impl.compat.iris.IrisPostSetupBackend
import net.thebrokenscript.brokencore.neoforge.mixin.client.NeoParticleEngineAccessor
import java.util.function.Consumer
import java.util.function.Predicate
import java.util.function.Supplier

private var renderTypeIndex = 0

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

    override fun registerFluid(fluid: Fluid) {
        // only needed on fabric
    }

    override fun particleProvider(
        engine: ParticleEngine,
        type: ParticleType<*>
    ): ParticleProvider<*>? =
        (engine as NeoParticleEngineAccessor).`bc$getProviders`()[BuiltInRegistries.PARTICLE_TYPE.getKey(type)]

    override fun isCustomShader(shader: ShaderInstance) = PlatformRenderingEvents.customShaders.contains(shader)

    override fun registerChunkRenderType(rt: RenderType) {
        rt.chunkLayerId = RenderType.CHUNK_BUFFER_LAYERS.size + renderTypeIndex++
    }

    override fun setChunkLayerId(rt: RenderType, id: Int) {
        rt.chunkLayerId = id
    }

    override fun getChunkLayerId(rt: RenderType): Int {
        return rt.chunkLayerId
    }

    override fun getBlockStateRenderTypes(level: ClientLevel, blockState: BlockState, pos: BlockPos): List<RenderType> {
        val mc = Minecraft.getInstance()

        val model = mc.blockRenderer.getBlockModel(blockState)
        val data = model.getModelData(level, pos, blockState, level.getModelData(pos))
        val rand = RandomSource.create(blockState.getSeed(pos))
        return model.getRenderTypes(blockState, rand, data).asList()
    }

    override fun renderParticles(
        particleEngine: ParticleEngine,
        lightTexture: LightTexture,
        camera: Camera,
        partialTick: Float,
        frustum: Frustum?,
        renderTypePredicate: Predicate<ParticleRenderType>
    ) {
        particleEngine.render(lightTexture, camera, partialTick, frustum, renderTypePredicate)
    }
}

@EventBusSubscriber(Dist.CLIENT)
object PlatformRenderingEvents {
    @JvmStatic
    @SubscribeEvent
    fun registerShaders(event: RegisterShadersEvent) {
        customShaders.clear()
        IrisCompat.terrainShaders.clear()

        for (item in shaderQueue) {
            val inst =
                XShaderInstance(event.resourceProvider, item.first.name, item.first.vertexFormat, item.first.allowIris)

            event.registerShader(inst) {
                customShaders.add(it)
                item.second.accept { it }
            }
        }

        for (item in irisTerrainShaderQueue) {
            val inst = XShaderInstance(event.resourceProvider, item.first.name, item.first.vertexFormat, true)

            event.registerShader(inst) {
                customShaders.add(it)
                item.second.accept(IrisPostSetupBackend.instance.mapSupplier(item.first) { it })
            }

            IrisCompat.terrainShaders.add(item.first)
        }

        registeredShaders = true
    }

    internal val shaderQueue = mutableListOf<Pair<ShaderInfo, Consumer<Supplier<ShaderInstance>>>>()
    internal val irisTerrainShaderQueue =
        mutableListOf<Pair<IrisTerrainShaderInfo, Consumer<Supplier<ShaderInstance>>>>()
    internal var registeredShaders = false
    internal val customShaders = mutableListOf<ShaderInstance>()
}
