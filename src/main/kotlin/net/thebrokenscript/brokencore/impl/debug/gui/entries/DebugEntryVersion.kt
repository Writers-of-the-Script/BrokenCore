package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.SharedConstants
import net.minecraft.client.ClientBrandRetriever
import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry

class DebugEntryVersion : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer,
        serverOrClientLevel: Level?,
        clientChunk: LevelChunk?,
        serverChunk: LevelChunk?
    ) {
        displayer.addPriorityLine(
            "Minecraft ${SharedConstants.getCurrentVersion().name} (${Minecraft.getInstance().launchedVersion}/${ClientBrandRetriever.getClientModName()})"
        )
    }

    override fun isAllowed(reducedDebugInfo: Boolean): Boolean {
        return true
    }
}