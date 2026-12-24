package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntrySectionPosition : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()

        if (entity != null) {
            val feetPos = minecraft.getCameraEntity()!!.blockPosition()

            displayer.addFactToGroup(DebugGroup.POSITION, "Section-Relative") { fact ->
                fact.value(
                    String.format("%02d %02d %02d", feetPos.x and 15, feetPos.y and 15, feetPos.z and 15)
                )
            }
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean) = true
}