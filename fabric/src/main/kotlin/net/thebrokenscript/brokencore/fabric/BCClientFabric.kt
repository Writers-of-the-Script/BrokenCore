package net.thebrokenscript.brokencore.fabric

import com.mojang.blaze3d.vertex.PoseStack
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents
import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener
import net.fabricmc.fabric.api.resource.ResourceManagerHelper
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.client.event.ClientPlayerEvents
import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.client.event.RenderStage
import net.thebrokenscript.brokencore.api.client.platform.PlatformParticleRegistry
import net.thebrokenscript.brokencore.api.client.shader.PostShaderManager
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.call
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.event.game.WorldEvents
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import net.thebrokenscript.brokencore.api.registry.handlers.*
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.client.BCClient
import net.thebrokenscript.brokencore.impl.client.OverlayLayer
import net.thebrokenscript.brokencore.impl.client.commands.BCClientCommands
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

class BCClientFabric : ClientModInitializer {
    companion object {
        @JvmField
        val LOGGER: Logger = LogManager.getLogger(BCClientFabric::class.java)

        private val overlayPhase = BrokenCore.id("overlay_phase")
    }

    override fun onInitializeClient() {
        val mod = FabricLoader.getInstance().getModContainer(BCApi.MOD_ID).get()
        LOGGER.info("Initializing BrokenCore (Client) v${mod.metadata.version.friendlyString}...")

        PlatformRenderingEvents.init()

        PlatformRegistries.INSTANCE.ensureRegistered()

        BCClient.init()

        (PlatformParticleRegistry.INSTANCE as PlatformParticleRegistryImpl).forEach { type, registration ->
            ParticleFactoryRegistry.getInstance().register(type, registration::create)
        }

        ClientTickEvents.END_CLIENT_TICK.register {
            BCClient.tick()
            ClientEvents.TICK_END.call(ClientEvents.Data())
        }

        ClientChunkEvents.CHUNK_LOAD.register { level, chunk ->
            WorldEvents.CHUNK_LOAD.call(WorldEvents.ChunkLoad(level, chunk, false))
        }
        ClientChunkEvents.CHUNK_UNLOAD.register { level, chunk ->
            WorldEvents.CHUNK_UNLOAD.call(WorldEvents.ChunkUnload(level, chunk))
        }

        ClientPlayConnectionEvents.JOIN.register { _, _, client ->
            client.player?.let { ClientPlayerEvents.CONNECT.call(ClientPlayerEvents.ClientPlayerData(it)) }
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, client ->
            client.player?.let { ClientPlayerEvents.DISCONNECT.call(ClientPlayerEvents.ClientPlayerData(it)) }
        }

        ClientLifecycleEvents.CLIENT_STARTED.register {
            ClientEvents.EARLY_STARTUP.call(ClientEvents.Data())
            ClientPlayerAnimationHandler.registerAll()
            ClientEvents.STARTUP.call(ClientEvents.Data())
        }
        ClientLifecycleEvents.CLIENT_STOPPING.register {
            ClientEvents.SHUTDOWN.call(ClientEvents.Data())
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            BCClientCommands.register(dispatcher)
        }

        HudRenderCallback.EVENT.register(overlayPhase) { graphics, tracker -> OverlayLayer.render(graphics, tracker) }
        HudRenderCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, overlayPhase)

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            object : IdentifiableResourceReloadListener, PreparableReloadListener by PostShaderManager.PostShaderReloadListener {
                override fun getFabricId() = BrokenCore.id("post_shaders")
            }
        )
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(ModelRenderTypeLoader)

        WorldRenderEvents.AFTER_ENTITIES.register { fireLevelStage(RenderStage.AFTER_ENTITIES, it) }
        WorldRenderEvents.AFTER_TRANSLUCENT.register { fireLevelStage(RenderStage.AFTER_TRANSLUCENT_BLOCKS, it) }
        WorldRenderEvents.LAST.register { fireLevelStage(RenderStage.AFTER_LEVEL, it) }

        PlatformKeyBindingsImpl.initClient()
        PlatformNetworkingImpl.initClient()
        ClientBlockEntityHandler.pushRenderers(ClientBlockEntityHandlerImpl)
        ClientEntityHandler.pushAll(ClientEntityHandlerImpl)
        ClientMenuHandler.pushScreens(ClientMenuHandlerImpl, true)
        ClientBlockHandler.pushColorHandlers(BlockHandlerImpl)

        LOGGER.info("Completed initialization!")
    }

    private fun fireLevelStage(stage: RenderStage, ctx: WorldRenderContext) {
        val frustum = ctx.frustum() ?: return
        RenderEvents.LEVEL_STAGE.call(
            RenderEvents.LevelStageData(
                stage,
                ctx.worldRenderer(),
                ctx.matrixStack() ?: PoseStack(),
                ctx.positionMatrix(),
                ctx.projectionMatrix(),
                0,
                ctx.tickCounter(),
                ctx.camera(),
                frustum,
            )
        )
    }
}
