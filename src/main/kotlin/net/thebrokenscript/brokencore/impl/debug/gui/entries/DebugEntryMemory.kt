package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import java.lang.management.GarbageCollectorMXBean
import java.lang.management.ManagementFactory
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong


class DebugEntryMemory : DebugScreenEntry {
    private val allocationRateCalculator = AllocationRateCalculator()

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val max = Runtime.getRuntime().maxMemory()
        val total = Runtime.getRuntime().totalMemory()
        val free = Runtime.getRuntime().freeMemory()
        val used = total - free

        displayer.addFactToGroup(DebugGroup.MEMORY, "Used") { fact ->
            fact
                .formattedValue("%2d", used * 100L / max)
                .text("% ")
                .formattedValue("%03d", bytesToMebibytes(used))
                .text("/")
                .formattedValue("%03d", bytesToMebibytes(max))
                .text("MiB")
        }

        displayer.addFactToGroup(DebugGroup.MEMORY, "Alloc rate") { fact ->
            fact.formattedValue(
                "%03d", bytesToMebibytes(this.allocationRateCalculator.bytesAllocatedPerSecond(used))
            ).text("MiB/s")
        }

        displayer.addFactToGroup(DebugGroup.MEMORY, "Allocated") { fact ->
            fact
                .formattedValue("%2d", total * 100L / max)
                .text("% ")
                .formattedValue("%03d", bytesToMebibytes(total))
                .text("MiB")
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean): Boolean {
        return true
    }

    private class AllocationRateCalculator {
        private var lastTime = 0L
        private var lastHeapUsage = -1L
        private var lastGcCounts = -1L
        private var lastRate = 0L

        fun bytesAllocatedPerSecond(currentHeapUsage: Long): Long {
            val time = System.currentTimeMillis()

            if (time - lastTime < UPDATE_INTERVAL_MS) {
                return lastRate
            }

            val gcCounts = gcCounts()

            if (lastTime != 0L && gcCounts == lastGcCounts) {
                val multiplier = TimeUnit.SECONDS.toMillis(1L).toDouble() / (time - lastTime)
                val delta = currentHeapUsage - lastHeapUsage

                lastRate = (delta * multiplier).roundToLong()
            }

            lastTime = time
            lastHeapUsage = currentHeapUsage
            lastGcCounts = gcCounts

            return lastRate
        }

        companion object {
            private const val UPDATE_INTERVAL_MS = 500
            private val GC_MBEANS: MutableList<GarbageCollectorMXBean> = ManagementFactory.getGarbageCollectorMXBeans()

            private fun gcCounts(): Long {
                var total = 0L

                for (gcBean in GC_MBEANS) {
                    total += gcBean.collectionCount
                }

                return total
            }
        }
    }

    companion object {
        private fun bytesToMebibytes(used: Long) = used / 1024L / 1024L
    }
}