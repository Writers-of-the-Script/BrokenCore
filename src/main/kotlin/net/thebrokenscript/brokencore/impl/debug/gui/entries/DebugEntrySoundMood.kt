package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.media.sound.engine
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry

class DebugEntrySoundMood : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()

        if (minecraft.player != null) {
            displayer.addFactToGroup(DebugGroup.MISC, "Sounds") { fact ->
                fact.text(minecraft.soundManager.engine.debugString)
            }

            displayer.addFactToGroup(DebugGroup.MISC, "Mood") { fact ->
                fact.formattedValue("%.2f", minecraft.player!!.currentMood * 100.0f).text("%")
            }
        }
    }
}