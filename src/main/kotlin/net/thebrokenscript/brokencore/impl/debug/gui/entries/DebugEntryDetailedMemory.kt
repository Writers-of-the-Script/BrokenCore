package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugFact
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import java.lang.management.ManagementFactory
import java.lang.management.MemoryUsage


class DebugEntryDetailedMemory : DebugScreenEntry {
    private val memoryBean = ManagementFactory.getMemoryMXBean()

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        displayer.addFactToGroup(DebugGroup.MEMORY, "Heap") { fact ->
            getMemoryUsage(fact, memoryBean.heapMemoryUsage)
        }

        displayer.addFactToGroup(DebugGroup.MEMORY, "Non-heap") { fact ->
            getMemoryUsage(fact, memoryBean.nonHeapMemoryUsage)
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean) = true

    companion object {
        private fun bytesToMebibytes(used: Long) = used / 1024L / 1024L

        private fun getMemoryUsage(fact: DebugFact, memoryUsage: MemoryUsage) {
            fact
                .text("i=")
                .formattedValue("%03d", bytesToMebibytes(memoryUsage.init))
                .text("MiB u=")
                .formattedValue("%03d", bytesToMebibytes(memoryUsage.used))
                .text("MiB c=")
                .formattedValue("%03d", bytesToMebibytes(memoryUsage.committed))
                .text("MiB m=")
                .formattedValue("%03d", bytesToMebibytes(memoryUsage.max))
                .text("MiB")
        }
    }
}