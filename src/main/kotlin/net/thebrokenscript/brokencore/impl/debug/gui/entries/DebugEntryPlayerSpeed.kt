package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.EntitySpeedDebugExt

class DebugEntryPlayerSpeed : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val ent = Minecraft.getInstance().cameraEntity

        if (ent != null) {
            displayer.addFactToGroup(DebugGroup.POSITION, "Speed") { fact ->
                fact
                    .formattedValue("%.3f", (ent as EntitySpeedDebugExt).`bc$getKnownSpeed`().length())
                    .text(" blocks/tick")
            }
        }
    }
}