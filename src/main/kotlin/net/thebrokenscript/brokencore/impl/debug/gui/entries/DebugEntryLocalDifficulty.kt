package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.dsl.isInsideBuildHeight
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryLocalDifficulty : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()

        if (entity != null && serverChunk != null && serverOrClientLevel is ServerLevel) {
            val feetPos = entity.blockPosition()

            if (serverOrClientLevel.isInsideBuildHeight(feetPos.y)) {
                val localDifficulty = serverOrClientLevel.getCurrentDifficultyAt(feetPos)

                displayer.addFactToGroup(DebugGroup.MISC, "Local Difficulty") { fact ->
                    fact
                        .formattedValue("%.2f", localDifficulty.effectiveDifficulty)
                        .text(" // ")
                        .formattedValue("%.2f", localDifficulty.specialMultiplier)
                }
            }
        }
    }
}