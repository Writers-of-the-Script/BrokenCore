package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.LevelRendererDebugExt


class DebugEntryChunkRenderStats : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val lr = Minecraft.getInstance().levelRenderer as LevelRendererDebugExt

        lr.`bc$betterSectionStatistics` { name, prov ->
            displayer.addFactToGroup(DebugGroup.CHUNK_RENDERING, name, prov)
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean): Boolean {
        return true
    }
}
