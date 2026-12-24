package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryTps : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val server = minecraft.singleplayerServer
        val connectionListener = minecraft.connection

        if (connectionListener != null && serverOrClientLevel != null) {
            val connection = connectionListener.getConnection()
            val averageSentPackets = connection.averageSentPackets
            val averageReceivedPackets = connection.averageReceivedPackets

            displayer.addFactToGroup(DebugGroup.MISC, "Server") { fact ->
                val tickRateManager = serverOrClientLevel.tickRateManager()

                var runStatus = if (tickRateManager.isSteppingForward) {
                    " (frozen - stepping)"
                } else if (tickRateManager.isFrozen()) {
                    " (frozen)"
                } else {
                    ""
                }

                if (server != null) {
                    val serverTickRateManager = server.tickRateManager()
                    val isSprinting = serverTickRateManager.isSprinting

                    if (isSprinting) {
                        runStatus = " (sprinting)"
                    }

                    val tpsTarget =
                        if (isSprinting) "-" else String.format("%.1f", tickRateManager.millisecondsPerTick())

                    fact
                        .value("Integrated")
                        .text(" @ ")
                        .formattedValue("%.1f", server.currentSmoothedTickTime)
                        .text("/")
                        .value(tpsTarget)
                        .text(" ms");
                } else {
                    fact.text("\"").value(connectionListener.serverBrand() ?: "").text("\"");
                }

                if (runStatus.isNotEmpty()) {
                    fact.text(" (").value(runStatus).text(")");
                }
            }

            displayer.addFactToGroup(DebugGroup.MISC, "Packets") { fact ->
                fact
                    .formattedValue("%.0f", averageSentPackets)
                    .text(" tx, ")
                    .formattedValue("%.0f", averageReceivedPackets)
                    .text(" rx")
            }
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean): Boolean {
        return true
    }
}