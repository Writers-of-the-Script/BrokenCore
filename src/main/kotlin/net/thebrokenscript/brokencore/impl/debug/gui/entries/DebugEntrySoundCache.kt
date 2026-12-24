package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.media.sound.engine
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.debug.util.SBLDebugOutput
import net.thebrokenscript.brokencore.impl.debug.util.getSoundCacheDebugStats
import kotlin.math.ceil

class DebugEntrySoundCache : DebugScreenEntry {
    override fun isAllowed(reducedDebugInfo: Boolean): Boolean = true

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val counter = SBLDebugOutput.Counter()
        val engine = MC.soundManager.engine

        engine.getSoundCacheDebugStats(counter)

        displayer.addFactToGroup(DebugGroup.MISC, "Sound Cache") { fact ->
            fact.value(counter.totalCount).text(" buffers, ").value(bytesToMegabytes(counter.totalSize)).text(" MiB")
        }
    }

    companion object {
        private fun bytesToMegabytes(used: Long): Long = ceil(used / 1024.0 / 1024.0).toLong()
    }
}