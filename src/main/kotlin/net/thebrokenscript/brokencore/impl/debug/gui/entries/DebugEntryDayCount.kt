package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryDayCount : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        if (serverOrClientLevel != null) {
            displayer.addFactToGroup(DebugGroup.MISC, "Day") { it.value(serverOrClientLevel.dayTime / 24000L) }
        }
    }
}