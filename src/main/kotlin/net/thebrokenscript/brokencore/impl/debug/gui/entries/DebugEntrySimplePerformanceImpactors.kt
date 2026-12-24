package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.CloudStatus
import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry

class DebugEntrySimplePerformanceImpactors : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val options = minecraft.options

        displayer.addFactToGroup(DebugGroup.PERFORMANCE_IMPACTORS, "Clouds") { fact ->
            val cloudStatus = options.cloudStatus().get()

            val clouds = when (cloudStatus) {
                CloudStatus.OFF -> ""
                CloudStatus.FAST -> "fast-clouds "
                CloudStatus.FANCY -> "fancy-clouds "
            }

            fact.value(clouds)
        }

        displayer.addFactToGroup(DebugGroup.PERFORMANCE_IMPACTORS, "Biome Blend") { fact ->
            fact.value(options.biomeBlendRadius().get())
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean) = true
}