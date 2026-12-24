package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.mixin.devtool.LevelRendererAccessor


class DebugEntryEntityRenderStats : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val clientLevel = Minecraft.getInstance().level ?: return
        val levelRenderer = Minecraft.getInstance().levelRenderer

        displayer.addFactToGroup(DebugGroup.MISC, "Entities") { fact ->
            fact
                .value((levelRenderer as LevelRendererAccessor).`bc$renderedEntities`())
                .text(" / ")
                .value(clientLevel.entityCount)
        }

        displayer.addFactToGroup(
            DebugGroup.MISC, "Simulation Distance"
        ) { fact -> fact.value(clientLevel.serverSimulationDistance) }
    }

    override fun isAllowed(reducedDebugInfo: Boolean): Boolean {
        return true
    }
}