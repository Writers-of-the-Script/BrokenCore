package net.thebrokenscript.brokencore.fabric

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents
import net.fabricmc.fabric.api.event.player.UseEntityCallback
import net.fabricmc.fabric.api.event.player.UseItemCallback
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.data.DataProvider
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.call
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.callCancelable
import net.thebrokenscript.brokencore.api.event.game.*
import net.thebrokenscript.brokencore.api.registry.handlers.EntityHandler
import net.thebrokenscript.brokencore.api.util.reflect.forceInitializeClasses
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.datagen.BCDataGen
import net.thebrokenscript.brokencore.impl.event.StoryEvents
import net.thebrokenscript.brokencore.impl.handlers.ServerChatHandler
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

class BCFabric : ModInitializer {
    companion object {
        @JvmField
        val LOGGER: Logger = LogManager.getLogger(BCFabric::class.java)

        private val CHAT_EVENT_PHASE = BrokenCore.id("chat_event_phase")
    }

    override fun onInitialize() {
        val mod = FabricLoader.getInstance().getModContainer(BCApi.MOD_ID).get()
        LOGGER.info("Initializing BrokenCore v${mod.metadata.version.friendlyString}...")

        BrokenCore.init()
        forceInitializeClasses<ForceRuntimeInit>()


        CommandRegistrationCallback.EVENT.register { dispatcher, buildContext, commandSelection ->
            RegistryEvents.REGISTER_COMMANDS.call(RegistryEvents.RegisterCommands(dispatcher, commandSelection, buildContext))
        }

        ServerMessageEvents.CHAT_MESSAGE.register(CHAT_EVENT_PHASE) { msg, sender, _ ->
            ServerChatHandler.handle(sender, msg.signedContent())
        }
        ServerMessageEvents.CHAT_MESSAGE.addPhaseOrdering(Event.DEFAULT_PHASE, CHAT_EVENT_PHASE)

        ServerChunkEvents.CHUNK_LOAD.register { level, chunk ->
            WorldEvents.CHUNK_LOAD.call(WorldEvents.ChunkLoad(level, chunk, false))
        }
        ServerChunkEvents.CHUNK_UNLOAD.register { level, chunk ->
            WorldEvents.CHUNK_UNLOAD.call(WorldEvents.ChunkUnload(level, chunk))
        }

        ServerWorldEvents.LOAD.register { _, level ->
            LevelLoadEvents.LOAD.call(LevelLoadEvents.Data(level))
        }

        ServerLifecycleEvents.SERVER_STARTING.register {
            PlatformNetworkingImpl.server = it
        }

        ServerLifecycleEvents.SERVER_STARTED.register { server ->
            ServerEvents.START.call(ServerEvents.Data(server))
            StoryEvents.serverStarting(server)
        }
        ServerLifecycleEvents.SERVER_STOPPING.register { server ->
            ServerEvents.STOP.call(ServerEvents.Data(server))
        }
        ServerLifecycleEvents.SERVER_STOPPED.register { PlatformNetworkingImpl.server = null }

        ServerTickEvents.START_SERVER_TICK.register { server ->
            ServerEvents.TICK_START.call(ServerEvents.Data(server))
        }
        ServerTickEvents.END_SERVER_TICK.register { server ->
            BrokenCore.tick(server)
            ServerEvents.TICK_END.call(ServerEvents.Data(server))
        }

        UseEntityCallback.EVENT.register { player, _, hand, target, _ ->
            val canceled = PlayerEvents.INTERACT_ENTITY.callCancelable(
                PlayerEvents.InteractEntity(player, hand, target.blockPosition(), null, target)
            )
            if (canceled) InteractionResult.FAIL else InteractionResult.PASS
        }

        UseItemCallback.EVENT.register { player, _, hand ->
            val stack = player.getItemInHand(hand)
            val canceled = PlayerEvents.USE_ITEM.callCancelable(PlayerEvents.UseItem(player, stack))
            if (canceled) InteractionResultHolder.fail(stack) else InteractionResultHolder.pass(stack)
        }

        EntityHandler.pushAll(EntityHandlerImpl)

        BCDataGenFabric.providers += BCDataGenFabric.Entry(BCApi.MOD_ID) { out, _ ->
            val list = mutableListOf<DataProvider>()
            BCDataGen.register(out, list::add)
            list
        }

        LOGGER.info("Completed initialization!")
    }
}
