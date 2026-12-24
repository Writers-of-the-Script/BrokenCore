package net.thebrokenscript.brokencore.impl.debug.gui.components

enum class DebugGroup(val title: String? = null, val accentColor: Int? = null, val preferredSide: ScreenSide? = null) {
    HELP("Help"),
    MISC,
    PRIORITY,
    LIGHT("Light", 16776960),
    LOOKING_AT_BLOCK("Looking At Block", 13369599),
    LOOKING_AT_FLUID("Looking At Fluid", 16763904),
    LOOKING_AT_ENTITY("Looking At Entity", 65484),
    MEMORY("Memory", 16751360, ScreenSide.RIGHT),
    POSITION("Position", 16777215, ScreenSide.LEFT),
    CHUNK_RENDERING("Chunk Rendering", 15773856),
    PERFORMANCE_IMPACTORS("Performance Impactors", 65280, ScreenSide.RIGHT),
    SYSTEM_SPECS("System Specs", 16711680, ScreenSide.RIGHT),
    HEIGHTMAP("Heightmap", 43775),
    CHUNK_GENERATION("Chunk Generation", 10092458),
    SPAWN_COUNTS("Entity Spawn Counts", 16729156);
}
