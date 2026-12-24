package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import kotlin.math.roundToInt


class DebugEntryGpuUtilization : DebugScreenEntry {
    private var gpuUtilization = 0.0
    private var time = 10f

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()

        if (time > 10f) {
            time = 0f
            gpuUtilization = minecraft.gpuUtilization
        } else {
            time += minecraft.timer.gameTimeDeltaTicks
        }

        displayer.addFactToGroup(DebugGroup.MISC, "GPU Utilization") { fact ->
            if (gpuUtilization > 100.0) {
                fact.text(Component.literal("100%").withColor(-65536))
            } else {
                fact.value(gpuUtilization.roundToInt()).text("%")
            }
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean): Boolean {
        return true
    }
}