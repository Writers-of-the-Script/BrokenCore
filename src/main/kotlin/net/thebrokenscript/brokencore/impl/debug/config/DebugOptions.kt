package net.thebrokenscript.brokencore.impl.debug.config

import net.thebrokenscript.brokencore.api.platform.PlatformUtil

object DebugOptions {
    val allStandalone = mutableMapOf<String, DebugOption>()
    val allGroups = mutableMapOf<String, DebugOptionGroup>()

    private fun single(name: String, defaultEnabled: Boolean = false) =
        DebugOption(name, defaultEnabled).also { allStandalone[name] = it }

    private fun register(name: String, defaultEnabled: Boolean = false) =
        DebugOptionGroup(name, defaultEnabled).also { allGroups[name] = it }

    // Standalone
    val DEBUG_ENABLED = single("debug_enabled", !PlatformUtil.isProduction())
    val SHOW_SERVER_DEBUG_VALUES = single("show_server_debug_values", true)

    // Groups
    val BEES = register("bees")
    val BEE_HIVES = register("bee_hives")
    val BRAINS = register("brains")
    val BREEZE_MOB = register("breeze_mob")
    val CHUNK_BORDERS = register("chunk_borders")
    val CHUNK_CULLING = register("chunk_culling")
    val CHUNKS = register("chunks")
    val COLLISION_BOXES = register("collision_boxes")
    val ENTITY_BLOCK_INTERSECTIONS = register("entity_block_intersections", false)
    val ENTITY_HITBOXES = register("entity_hitboxes")
    val GAME_EVENT_LISTENERS = register("game_event_listeners")
    val GAME_EVENTS = register("game_events")
    val GAME_TEST_BLOCK_HIGHLIGHTS = register("game_test_block_highlights")
    val GOAL_SELECTORS = register("goal_selectors")
    val HEIGHTMAPS = register("heightmaps")
    val LIGHTING = register("lighting")
    val NEIGHBOR_UPDATES = register("neighbor_updates")
    val PATHFINDING = register("pathfinding")
    val POIS = register("pois")
    val RAIDS = register("raids")
    val SKY_LIGHT_SECTIONS = register("sky_light_sections")
    val SOLID_FACES = register("solid_faces")
    val STRUCTURES = register("structures")
    val SUPPORT_BLOCKS = register("support_blocks")
    val VILLAGE_SECTIONS = register("village_sections")
    val WATER = register("water")

    // Chunk Culling
    val CHUNK_CULLING_SHOW_SECTION_PATHS = CHUNK_CULLING.child("show_section_paths", false)
    val CHUNK_CULLING_SHOW_SECTION_VISIBILITY = CHUNK_CULLING.child("show_section_visibility", false)

    // Lighting
    val LIGHTING_SHOW_BLOCK_LIGHT = LIGHTING.child("show_block_light", false)
    val LIGHTING_SHOW_SKY_LIGHT = LIGHTING.child("show_sky_light", false)

    // Brains
    val BRAIN_TEXT_NAME = BRAINS.text("name", DebugTextStatus.SHOW_FOR_ALL)
    val BRAIN_TEXT_PROFESSION = BRAINS.text("profession", DebugTextStatus.SHOW_FOR_SELECTED)
    val BRAIN_TEXT_HEALTH = BRAINS.text("health", DebugTextStatus.SHOW_FOR_SELECTED)
    val BRAIN_TEXT_INVENTORY = BRAINS.text("inventory", DebugTextStatus.SHOW_FOR_SELECTED)
    val BRAIN_TEXT_BEHAVIORS = BRAINS.text("behaviors", DebugTextStatus.SHOW_FOR_SELECTED)
    val BRAIN_TEXT_ACTIVITIES = BRAINS.text("activities", DebugTextStatus.SHOW_FOR_SELECTED)
    val BRAIN_TEXT_ANGER_LEVEL = BRAINS.text("anger_level", DebugTextStatus.SHOW_FOR_SELECTED)
    val BRAIN_TEXT_GOSSIPS = BRAINS.text("gossips", DebugTextStatus.SHOW_FOR_SELECTED)
    val BRAIN_TEXT_WANTS_GOLEM = BRAINS.text("wants_golem", DebugTextStatus.SHOW_FOR_ALL)
    val BRAIN_TEXT_MEMORIES = BRAINS.text("memories", DebugTextStatus.SHOW_FOR_SELECTED)

    fun reset() {
        for (opt in allStandalone.values) opt.setDefault()
        for (group in allGroups.values) group.setDefault()
    }
}
