package net.thebrokenscript.brokencore.api.registry

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.entity.SpawnConditions
import net.thebrokenscript.brokencore.api.event.RandomEvent
import net.thebrokenscript.brokencore.api.event.StoryEvent
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import net.thebrokenscript.brokencore.api.responses.ChatResponse
import net.thebrokenscript.brokencore.api.responses.ChatResponseAction
import net.thebrokenscript.brokencore.api.responses.ChatResponseCondition
import net.thebrokenscript.brokencore.api.responses.DataChatResponse
import net.thebrokenscript.brokencore.api.structure_nodes.registry.StructureNodeType
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import org.jetbrains.annotations.ApiStatus

/**
 * Registries for many features of BrokenCore, like [RandomEvent]s and [ChatResponse]s.
 */
@ForceRuntimeInit
object BCRegistries {
    /**
     * The key for the [RandomEvent] registry.
     */
    @JvmField
    val EVENTS_KEY: ResourceKey<Registry<RandomEvent>> = ResourceKey.createRegistryKey(BrokenCore.id("events"))

    /**
     * The key for the [ChatResponse] registry.
     */
    @JvmField
    val CHAT_RESPONSE_KEY: ResourceKey<Registry<ChatResponse>> =
        ResourceKey.createRegistryKey(BrokenCore.id("chat_responses"))
    /**
     * The key for the [DataChatResponse] registry.
     */
    @JvmField
    val DATA_CHAT_RESPONSE_KEY: ResourceKey<Registry<DataChatResponse>> =
        PlatformRegistries.INSTANCE.registerDatapackRegistry(
            ResourceKey.createRegistryKey(BrokenCore.id("data_chat_responses")),
            DataChatResponse.CODEC
        )

    /**
     * The key for the [StructureNodeType] registry.
     */
    @JvmField
    @UnfinishedApi
    val STRUCTURE_NODE_TYPE_KEY: ResourceKey<Registry<StructureNodeType<*>>> =
        ResourceKey.createRegistryKey(BrokenCore.id("structure_node_type"))

    /**
     * The key for the [ChatResponseCondition] registry.
     */
    @JvmField
    val CHAT_RESPONSE_CONDITION_KEY: ResourceKey<Registry<ChatResponseCondition>> =
        ResourceKey.createRegistryKey(BrokenCore.id("chat_response_condition"))

    /**
     * The key for the [ChatResponseAction] registry.
     */
    @JvmField
    val CHAT_RESPONSE_ACTION_KEY: ResourceKey<Registry<ChatResponseAction>> =
        ResourceKey.createRegistryKey(BrokenCore.id("chat_response_action"))


    /**
     * The key for the [SpawnConditions] registry.
     */
    @JvmField
    val SPAWN_CONDITIONS_KEY: ResourceKey<Registry<SpawnConditions>> =
        ResourceKey.createRegistryKey(BrokenCore.id("spawn_conditions"))

    /**
     * The key for the [StoryEvent] registry.
     */
    @JvmField
    val STORY_EVENTS_KEY: ResourceKey<Registry<StoryEvent>> =
        ResourceKey.createRegistryKey(BrokenCore.id("story_events"))

    /**
     * The [RandomEvent] registry. Register your events to it!
     */
    @JvmField
    val EVENT: Registry<RandomEvent> = PlatformRegistries.INSTANCE.createSyncedRegistry(EVENTS_KEY)

    /**
     * The [ChatResponse] registry. Register your chat responses to it!
     */
    @JvmField
    val CHAT_RESPONSE: Registry<ChatResponse> = PlatformRegistries.INSTANCE.createSyncedRegistry(CHAT_RESPONSE_KEY)

    /**
     * The [StructureNodeType] registry. Register your structure node types to it!
     */
    @JvmField
    @UnfinishedApi
    val STRUCTURE_NODE_TYPE: Registry<StructureNodeType<*>> = PlatformRegistries.INSTANCE.createSyncedRegistry(STRUCTURE_NODE_TYPE_KEY)


    /**
     * The [ChatResponseCondition] registry. Register your chat response conditions to it!
     */
    @JvmField
    val CHAT_RESPONSE_CONDITION: Registry<ChatResponseCondition> = PlatformRegistries.INSTANCE.createSyncedRegistry(CHAT_RESPONSE_CONDITION_KEY)

    /**
     * The [ChatResponseAction] registry. Register your chat response actions to it!
     */
    @JvmField
    val CHAT_RESPONSE_ACTION: Registry<ChatResponseAction> = PlatformRegistries.INSTANCE.createSyncedRegistry(CHAT_RESPONSE_ACTION_KEY)


    /**
     * The [SpawnConditions] registry. Register your spawn conditions to it!
     */
    @JvmField
    val SPAWN_CONDITIONS: Registry<SpawnConditions> =
        PlatformRegistries.INSTANCE.createSyncedRegistry(SPAWN_CONDITIONS_KEY)

    /**
     * The [StoryEvent] registry. Register your story events to it!
     */
    @JvmField
    val STORY_EVENTS: Registry<StoryEvent> = PlatformRegistries.INSTANCE.createSyncedRegistry(STORY_EVENTS_KEY)

    @ApiStatus.Internal
    @JvmStatic
    fun init() = Unit
}