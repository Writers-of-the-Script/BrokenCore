package net.thebrokenscript.brokencore.impl.debug.subscriptions

import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.impl.debug.DebugRegistries
import net.thebrokenscript.brokencore.impl.debug.info.*
import net.thebrokenscript.brokencore.impl.debug.util.ExtraStreamCodecs

object DebugSubscriptions {
    @JvmField
    val DEDICATED_SERVER_TICK_TIME = simple("dedicated_server_tick_time")

    @JvmField
    val BEES = value("bees", DebugBeeInfo.STREAM_CODEC)

    @JvmField
    val BRAINS = value("brains", DebugBrainDump.STREAM_CODEC)

    @JvmField
    val BREEZES = value("breezes", DebugBreezeInfo.STREAM_CODEC)

    @JvmField
    val GOAL_SELECTORS = value("goal_selectors", DebugGoalInfo.STREAM_CODEC)

    @JvmField
    val ENTITY_PATHS = value("entity_paths", DebugPathInfo.STREAM_CODEC)

    @JvmField
    val ENTITY_BLOCK_INTERSECTIONS = temp("entity_block_intersections", DebugEntityBlockIntersection.STREAM_CODEC, 100)

    @JvmField
    val BEE_HIVES = value("bee_hives", DebugHiveInfo.STREAM_CODEC)

    @JvmField
    val POIS = value("pois", DebugPoiInfo.STREAM_CODEC)

    @JvmField
    val VILLAGE_SECTIONS = value("village_sections", ExtraStreamCodecs.UNIT)

    @JvmField
    val RAIDS = value("raids", BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()))

    @JvmField
    val STRUCTURES = value("structures", DebugStructureInfo.STREAM_CODEC.apply(ByteBufCodecs.list()))

    @JvmField
    val GAME_EVENT_LISTENERS = value("game_event_listeners", DebugGameEventListenerInfo.STREAM_CODEC)

    @JvmField
    val NEIGHBOR_UPDATES = temp("neighbor_updates", BlockPos.STREAM_CODEC, 200)

    @JvmField
    val GAME_EVENTS = temp("game_events", DebugGameEventInfo.STREAM_CODEC, 60)

    fun bootstrap(): DebugSubscription<*> = DEDICATED_SERVER_TICK_TIME

    @Suppress("SameParameterValue")
    private fun simple(id: String): DebugSubscription<*> = Registry.register(
        DebugRegistries.DEBUG_SUBSCRIPTION, ResourceLocation.withDefaultNamespace(id), DebugSubscription<Any>(null)
    )

    private fun <T> value(id: String, codec: StreamCodec<in RegistryFriendlyByteBuf, T>): DebugSubscription<T> =
        Registry.register(
            DebugRegistries.DEBUG_SUBSCRIPTION, ResourceLocation.withDefaultNamespace(id), DebugSubscription(codec)
        )

    private fun <T> temp(
        id: String, codec: StreamCodec<in RegistryFriendlyByteBuf, T>, expireAfterTicks: Int
    ): DebugSubscription<T> = Registry.register(
        DebugRegistries.DEBUG_SUBSCRIPTION,
        ResourceLocation.withDefaultNamespace(id),
        DebugSubscription(codec, expireAfterTicks)
    )
}