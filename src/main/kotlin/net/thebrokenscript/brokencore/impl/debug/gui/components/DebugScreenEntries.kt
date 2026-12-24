package net.thebrokenscript.brokencore.impl.debug.gui.components

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.impl.debug.gui.entries.*

object DebugScreenEntries {
    private val ENTRIES_BY_ID: MutableMap<ResourceLocation, DebugScreenEntry> = mutableMapOf()

    val GAME_VERSION = register("game_version", DebugEntryVersion())
    val FPS = register("fps", DebugEntryFps())
    val TPS = register("tps", DebugEntryTps())
    val MEMORY = register("memory", DebugEntryMemory())
    val DETAILED_MEMORY = register("detailed_memory", DebugEntryDetailedMemory())
    val SYSTEM_SPECS = register("system_specs", DebugEntrySystemSpecs())
    val LOOKING_AT_BLOCK_STATE = register("looking_at_block_state", DebugEntryLookingAt.BlockStateInfo())
    val LOOKING_AT_BLOCK_TAGS = register("looking_at_block_tags", DebugEntryLookingAt.BlockTagInfo())
    val LOOKING_AT_FLUID_STATE = register("looking_at_fluid_state", DebugEntryLookingAt.FluidStateInfo())
    val LOOKING_AT_FLUID_TAGS = register("looking_at_fluid_tags", DebugEntryLookingAt.FluidTagInfo())
    val LOOKING_AT_ENTITY = register("looking_at_entity", DebugEntryLookingAtEntity())
    val LOOKING_AT_ENTITY_TAGS = register("looking_at_entity_tags", DebugEntryLookingAtEntityTags())
    val CHUNK_RENDER_STATS = register("chunk_render_stats", DebugEntryChunkRenderStats())
    val CHUNK_GENERATION_STATS = register("chunk_generation_stats", DebugEntryChunkGeneration())
    val ENTITY_RENDER_STATS = register("entity_render_stats", DebugEntryEntityRenderStats())
    val PARTICLE_RENDER_STATS = register("particle_render_stats", DebugEntryParticleRenderStats())
    val CHUNK_SOURCE_STATS = register("chunk_source_stats", DebugEntryChunkSourceStats())
    val CHUNK_SECTION_STATUS = register("chunk_section_status", DebugEntryChunkSectionStatus())
    val CHUNK_LOAD_STATUS = register("chunk_load_status", DebugEntryChunkLoadStatus())
    val PLAYER_POSITION = register("player_position", DebugEntryPosition())
    val PLAYER_SECTION_POSITION = register("player_section_position", DebugEntrySectionPosition())
    val PLAYER_SPEED = register("player_speed", DebugEntryPlayerSpeed())
    val LIGHT_LEVELS = register("light_levels", DebugEntryLight())
    val LIGHTMAP_TEXTURE = register("lightmap_texture", DebugEntryLightmapTexture())
    val HEIGHTMAP = register("heightmap", DebugEntryHeightmap())
    val BIOME = register("biome", DebugEntryBiome())
    val LOCAL_DIFFICULTY = register("local_difficulty", DebugEntryLocalDifficulty())
    val DAY_COUNT = register("day_count", DebugEntryDayCount())
    val ENTITY_SPAWN_COUNTS = register("entity_spawn_counts", DebugEntrySpawnCounts())
    val SOUND_MOOD = register("sound_mood", DebugEntrySoundMood())
    val SOUND_CACHE = register("sound_cache", DebugEntrySoundCache())
    val POST_EFFECTS = register("post_effects", DebugEntryPostEffects())
    val GPU_UTILIZATION = register("gpu_utilization", DebugEntryGpuUtilization())
    val SIMPLE_PERFORMANCE_IMPACTORS = register("simple_performance_impactors", DebugEntrySimplePerformanceImpactors())

    val PROFILES: Map<DebugScreenProfile, Map<ResourceLocation, DebugScreenEntryStatus>>

    private fun register(id: String, entry: DebugScreenEntry) =
        register(ResourceLocation.withDefaultNamespace(id), entry)

    private fun register(id: ResourceLocation, entry: DebugScreenEntry): ResourceLocation {
        ENTRIES_BY_ID[id] = entry
        return id
    }

    fun allEntries(): Map<ResourceLocation, DebugScreenEntry> = ENTRIES_BY_ID.toMap()
    fun getEntry(id: ResourceLocation): DebugScreenEntry? = ENTRIES_BY_ID[id]

    init {
        val defaultProfile = mapOf(
            GAME_VERSION to DebugScreenEntryStatus.IN_OVERLAY,
            TPS to DebugScreenEntryStatus.IN_OVERLAY,
            FPS to DebugScreenEntryStatus.IN_OVERLAY,
            MEMORY to DebugScreenEntryStatus.IN_OVERLAY,
            SYSTEM_SPECS to DebugScreenEntryStatus.IN_OVERLAY,
            PLAYER_POSITION to DebugScreenEntryStatus.IN_OVERLAY,
            PLAYER_SECTION_POSITION to DebugScreenEntryStatus.IN_OVERLAY,
            SIMPLE_PERFORMANCE_IMPACTORS to DebugScreenEntryStatus.IN_OVERLAY,
        )

        val performance = mapOf(
            TPS to DebugScreenEntryStatus.IN_OVERLAY,
            FPS to DebugScreenEntryStatus.ALWAYS_ON,
            GPU_UTILIZATION to DebugScreenEntryStatus.IN_OVERLAY,
            MEMORY to DebugScreenEntryStatus.IN_OVERLAY,
            SIMPLE_PERFORMANCE_IMPACTORS to DebugScreenEntryStatus.IN_OVERLAY,
        )

        PROFILES = mapOf(
            DebugScreenProfile.DEFAULT to defaultProfile, DebugScreenProfile.PERFORMANCE to performance
        )
    }
}
