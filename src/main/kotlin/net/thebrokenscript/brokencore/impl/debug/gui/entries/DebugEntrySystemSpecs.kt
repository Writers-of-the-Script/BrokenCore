package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.debug.util.system.DeviceInfo
import net.thebrokenscript.brokencore.impl.debug.util.system.DeviceType
import oshi.SystemInfo
import java.util.*


class DebugEntrySystemSpecs : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val deviceInfo = DeviceInfo.get()
        val window = Minecraft.getInstance().window

        displayer.addFactToGroup(DebugGroup.SYSTEM_SPECS, "Java") { fact ->
            fact.value(System.getProperty("java.version"))
        }

        displayer.addFactToGroup(DebugGroup.SYSTEM_SPECS, "CPU") { fact -> fact.value(cpuInfo ?: "") }

        displayer.addFactToGroup(DebugGroup.SYSTEM_SPECS, "Display") { fact ->
            fact.value(window.width).text("x").value(window.height).text(" (").value(deviceInfo.vendorName).text(")")
        }

        displayer.addFactToGroup(DebugGroup.SYSTEM_SPECS, "Window") { fact ->
            fact.value(window.screenWidth).text("x").value(window.screenHeight)
        }

        displayer.addToGroup(
            DebugGroup.SYSTEM_SPECS, listOf(
                String.format(Locale.ROOT, "%s%s", deviceInfo.name, typeName(deviceInfo.type)), String.format(
                    Locale.ROOT, "%s %s", deviceInfo.backendName, firstLine(deviceInfo.driverInfo)
                )
            )
        )
    }

    private fun firstLine(value: String) = value.lineSequence().firstOrNull() ?: value

    private fun typeName(type: DeviceType) = when (type) {
        DeviceType.OTHER -> ""
        DeviceType.INTEGRATED -> " (iGPU)"
        DeviceType.DISCRETE -> " (dGPU)"
        DeviceType.VIRTUAL -> " (vGPU)"
        DeviceType.CPU -> " (software)"
    }

    override fun isAllowed(reducedDebugInfo: Boolean) = true

    companion object {
        var cpuInfo: String? = null
            get() {
                if (field == null) {
                    field = "<unknown>"

                    try {
                        val processor = SystemInfo().hardware.processor

                        field = "${processor.logicalProcessorCount}x ${processor.processorIdentifier.name}".replace(
                            "\\s+".toRegex(), " "
                        )
                    } catch (_: Throwable) {
                    }
                }

                return field
            }
            private set
    }
}