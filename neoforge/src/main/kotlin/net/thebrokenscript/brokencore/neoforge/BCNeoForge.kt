package net.thebrokenscript.brokencore.neoforge

import net.minecraft.world.InteractionResult
import net.minecraft.world.level.Level
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.event.ItemAttributeModifierEvent
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.ServerChatEvent
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
import net.neoforged.neoforge.event.entity.EntityMountEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.neoforge.event.level.ChunkEvent
import net.neoforged.neoforge.event.level.LevelEvent
import net.neoforged.neoforge.event.server.ServerStartedEvent
import net.neoforged.neoforge.event.server.ServerStoppingEvent
import net.neoforged.neoforge.event.tick.ServerTickEvent
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.call
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.callCancelable
import net.thebrokenscript.brokencore.api.event.game.*
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.datagen.BCDataGen
import net.thebrokenscript.brokencore.impl.event.StoryEvents
import net.thebrokenscript.brokencore.impl.handlers.ServerChatHandler
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

// TODO: change event hooks into mixins, for performance. EVENT_BUS sucks

@Mod(BCApi.MOD_ID)
class BCNeoForge(modBus: IEventBus) {
    companion object {
        @JvmField
        val LOGGER: Logger = LogManager.getLogger(BCNeoForge::class.java)
    }

    var initialized = false

    init {
        val mod = ModList.get().getModContainerById(BCApi.MOD_ID).get()

        LOGGER.info("Initializing BrokenCore v${mod.modInfo.version}...")

        if (!initialized) {
            initialized = true
            BrokenCore.init()
        }

        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post::class.java) {
            BrokenCore.tick(it.server)
        }

        NeoForge.EVENT_BUS.addListener(LevelEvent.Load::class.java) {
            val level = it.level as? Level ?: return@addListener
            LevelLoadEvents.LOAD.call(LevelLoadEvents.Data(level))
        }

        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ServerChatEvent::class.java) {
            ServerChatHandler.handle(it.player, it.rawText)
        }

        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent::class.java) {
            RegistryEvents.REGISTER_COMMANDS.call(
                RegistryEvents.RegisterCommands(
                    it.dispatcher, it.commandSelection, it.buildContext
                )
            )
        }

        NeoForge.EVENT_BUS.addListener(ServerStartedEvent::class.java) {
            StoryEvents.serverStarting(it.server)
        }

        NeoForge.EVENT_BUS.addListener(ServerStartedEvent::class.java) {
            ServerEvents.START.call(ServerEvents.Data(it.server))
        }

        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent::class.java) {
            ServerEvents.STOP.call(ServerEvents.Data(it.server))
        }

        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Pre::class.java) {
            ServerEvents.TICK_START.call(ServerEvents.Data(it.server))
        }

        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post::class.java) {
            ServerEvents.TICK_END.call(ServerEvents.Data(it.server))
        }

        NeoForge.EVENT_BUS.addListener(EntityMountEvent::class.java) {
            val cancel = EntityEvents.MOUNT.callCancelable(
                EntityEvents.Mount(
                    it.entityMounting, it.entityBeingMounted, it.level, it.isMounting
                )
            )

            if (cancel) it.isCanceled = true
        }

        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteract::class.java) {
            val cancel = PlayerEvents.INTERACT_ENTITY.callCancelable(
                PlayerEvents.InteractEntity(
                    it.entity, it.hand, it.pos, it.face, it.target
                )
            )

            if (cancel) it.cancellationResult = InteractionResult.FAIL
        }

        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent::class.java) {
            if (EntityEvents.SPAWN.callCancelable(EntityEvents.Spawn(it.entity))) {
                it.isCanceled = true
            }
        }

        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickItem::class.java) {
            val cancel = PlayerEvents.USE_ITEM.callCancelable(PlayerEvents.UseItem(it.entity, it.itemStack))

            if (cancel) it.isCanceled = true
        }

        NeoForge.EVENT_BUS.addListener(BlockEvent.EntityPlaceEvent::class.java) {
            val cancel = WorldEvents.PLACE_BLOCK.callCancelable(
                WorldEvents.PlaceBlock(
                    it.pos, it.level, it.entity, it.state, it.isCanceled
                )
            )

            if (cancel) it.isCanceled = true
        }

        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load::class.java) {
            WorldEvents.CHUNK_LOAD.call(WorldEvents.ChunkLoad(it.level, it.chunk, it.isNewChunk))
        }

        NeoForge.EVENT_BUS.addListener(ChunkEvent.Unload::class.java) {
            WorldEvents.CHUNK_UNLOAD.call(WorldEvents.ChunkUnload(it.level, it.chunk))
        }

        NeoForge.EVENT_BUS.addListener(ItemAttributeModifierEvent::class.java) {
            ItemEvents.MODIFY_ATTRIBUTES.call(
                ItemEvents.ModifyAttributes(
                    it.itemStack, it::removeModifier, it::addModifier
                )
            )
        }

        modBus.addListener(GatherDataEvent::class.java) { event ->
            BCDataGen.register(event.generator.packOutput, event::addProvider)
        }

        LOGGER.info("Completed initialization!")
    }
}
