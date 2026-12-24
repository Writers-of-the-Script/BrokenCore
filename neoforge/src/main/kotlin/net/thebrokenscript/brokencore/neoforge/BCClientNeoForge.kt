package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.renderer.culling.Frustum
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent
import net.neoforged.neoforge.client.event.*
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.GameShuttingDownEvent
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.client.BCShaderReload
import net.thebrokenscript.brokencore.api.client.config.BrokenConfigScreen
import net.thebrokenscript.brokencore.api.client.event.ClientPlayerEvents
import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.client.event.RenderStage
import net.thebrokenscript.brokencore.api.client.shader.PostShaderManager
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.call
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.registry.handlers.ClientPlayerAnimationHandler
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.client.BCClient
import net.thebrokenscript.brokencore.impl.client.OverlayLayer
import net.thebrokenscript.brokencore.impl.client.commands.BCClientCommands
import net.thebrokenscript.brokencore.impl.compat.iris.IrisCompat
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Mod(value = BCApi.MOD_ID, dist = [Dist.CLIENT])
class BCClientNeoForge(modBus: IEventBus) {
    companion object {
        @JvmField
        val LOGGER: Logger = LogManager.getLogger(BCClientNeoForge::class.java)

        private var registeredOverlay = false
    }

    init {
        val mod = ModList.get().getModContainerById(BCApi.MOD_ID).get()
        LOGGER.info("Initializing BrokenCore (Client) v${mod.modInfo.version}...")

        mod.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { _, parent ->
            BrokenConfigScreen(BCConfigs, parent, mod.modInfo.displayName.c)
        })

        BCClient.init()

        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn::class.java) {
            val entity = it.player

            ClientPlayerEvents.CONNECT.call(
                ClientPlayerEvents.ClientPlayerData(entity)
            )
        }

        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut::class.java) {
            val entity = it.player ?: return@addListener

            ClientPlayerEvents.DISCONNECT.call(
                ClientPlayerEvents.ClientPlayerData(entity)
            )
        }

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post::class.java) {
            BCClient.tick()
            ClientEvents.TICK_END.call(ClientEvents.Data())
        }

        modBus.addListener(FMLClientSetupEvent::class.java) {
            ClientEvents.EARLY_STARTUP.call(ClientEvents.Data())

            ClientPlayerAnimationHandler.registerAll()
        }

        modBus.addListener(FMLLoadCompleteEvent::class.java) {
            ClientEvents.STARTUP.call(ClientEvents.Data())
        }

        NeoForge.EVENT_BUS.addListener(GameShuttingDownEvent::class.java) {
            ClientEvents.SHUTDOWN.call(ClientEvents.Data())
        }

        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent::class.java) {
            BCClientCommands.register(it.dispatcher)
        }

        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent::class.java) {
            if (IrisCompat.renderingShadowPass()) return@addListener

            val stage = when (it.stage) {
                RenderLevelStageEvent.Stage.AFTER_SKY -> RenderStage.AFTER_SKY
                RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS -> RenderStage.AFTER_SOLID_BLOCKS
                RenderLevelStageEvent.Stage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS -> RenderStage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS
                RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS -> RenderStage.AFTER_CUTOUT_BLOCKS
                RenderLevelStageEvent.Stage.AFTER_ENTITIES -> RenderStage.AFTER_ENTITIES
                RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES -> RenderStage.AFTER_BLOCK_ENTITIES
                RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS -> RenderStage.AFTER_TRANSLUCENT_BLOCKS
                RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS -> RenderStage.AFTER_TRIPWIRE_BLOCKS
                RenderLevelStageEvent.Stage.AFTER_PARTICLES -> RenderStage.AFTER_PARTICLES
                RenderLevelStageEvent.Stage.AFTER_WEATHER -> RenderStage.AFTER_WEATHER
                RenderLevelStageEvent.Stage.AFTER_LEVEL -> RenderStage.AFTER_LEVEL
                else -> return@addListener
            }
            val frustum: Frustum = it.frustum ?: return@addListener

            val data = RenderEvents.LevelStageData(
                stage,
                it.levelRenderer,
                it.poseStack,
                it.modelViewMatrix,
                it.projectionMatrix,
                it.renderTick,
                it.partialTick,
                it.camera,
                frustum
            )

            RenderEvents.LEVEL_STAGE.call(data)
        }

        modBus.addListener(RegisterGuiLayersEvent::class.java) {
            // For some reason this event gets fired twice???
            if (!registeredOverlay) {
                it.registerAboveAll(BrokenCore.id("overlays"), OverlayLayer)
                registeredOverlay = true
            }
        }

        modBus.addListener(RegisterClientReloadListenersEvent::class.java) {
            it.registerReloadListener(PostShaderManager.PostShaderReloadListener)
            it.registerReloadListener(BCShaderReload)
        }

        LOGGER.info("Completed initialization!")
    }
}
