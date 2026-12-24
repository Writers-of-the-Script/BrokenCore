package net.thebrokenscript.brokencore.impl.debug.gui.components

import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk


interface DebugScreenEntry {
    fun display(
        displayer: DebugScreenDisplayer,
        serverOrClientLevel: Level?,
        clientChunk: LevelChunk?,
        serverChunk: LevelChunk?
    )

    fun isAllowed(reducedDebugInfo: Boolean): Boolean = !reducedDebugInfo
    fun category(): DebugEntryCategory = DebugEntryCategory.SCREEN_TEXT
}