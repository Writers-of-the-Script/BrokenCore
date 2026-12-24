package net.thebrokenscript.brokencore.impl.debug.gui.screen_options

import com.mojang.datafixers.DataFixUtils
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.debugchart.LocalSampleLogger
import net.minecraft.util.debugchart.TpsDebugDimensions
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.thebrokenscript.brokencore.api.platform.PlatformKeyBindings
import net.thebrokenscript.brokencore.impl.debug.gui.components.*
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntries.getEntry
import net.thebrokenscript.brokencore.impl.debug.subscribers.RemoteDebugSampleType
import net.thebrokenscript.brokencore.impl.debug.util.debugEntries
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer


class DebugScreenOverlay(private val minecraft: Minecraft) {
    private val font: Font = minecraft.font

    private var lastPos: ChunkPos? = null
    private var clientChunk: LevelChunk? = null
    private var serverChunk: CompletableFuture<LevelChunk>? = null
    private var renderFpsCharts = false
    private var renderNetworkCharts = false
    private val frameTimeLogger = LocalSampleLogger(1)

    private val leftColumn = DebugColumn(ScreenSide.LEFT)
    private val rightColumn = DebugColumn(ScreenSide.RIGHT)

    val tickTimeLogger = LocalSampleLogger(TpsDebugDimensions.entries.size)
    val pingLogger = LocalSampleLogger(1)
    val bandwidthLogger = LocalSampleLogger(1)

    private val remoteSupportingLoggers = mutableMapOf(RemoteDebugSampleType.TICK_TIME to tickTimeLogger)

    fun clearChunkCache() {
        serverChunk = null
        clientChunk = null
    }

    fun render(graphics: GuiGraphics) {
        if (minecraft.isGameLoadFinished) {
            val visibleEntries = minecraft.debugEntries?.getCurrentlyEnabled()

            if (visibleEntries?.isEmpty() == false) {
                val chunkPos: ChunkPos?

                if (minecraft.getCameraEntity() != null && minecraft.level != null) {
                    val feetPos = minecraft.getCameraEntity()!!.blockPosition()
                    chunkPos = ChunkPos(feetPos)
                } else {
                    chunkPos = null
                }

                if (!Objects.equals(lastPos, chunkPos)) {
                    lastPos = chunkPos
                    clearChunkCache()
                }

                val leftPriority = DebugGroupContents(DebugGroup.PRIORITY)
                val rightPriority = DebugGroupContents(DebugGroup.PRIORITY)
                val groups = mutableMapOf<DebugGroup, DebugGroupContents>()

                val displayer: DebugScreenDisplayer = object : DebugScreenDisplayer {
                    override fun addPriorityLine(line: String) {
                        if (leftPriority.lines.size > rightPriority.lines.size) {
                            rightPriority.lines.add(line)
                        } else {
                            leftPriority.lines.add(line)
                        }
                    }

                    override fun addToGroup(group: DebugGroup, lines: Collection<String>) {
                        groups.computeIfAbsent(group, ::DebugGroupContents).lines.addAll(lines)
                    }

                    override fun addToGroup(group: DebugGroup, vararg lines: String) {
                        groups.computeIfAbsent(group, ::DebugGroupContents).lines.addAll(lines)
                    }

                    override fun addFactToGroup(group: DebugGroup, name: String, builder: Consumer<DebugFact>) {
                        val fact = DebugFact()

                        builder.accept(fact)

                        groups.computeIfAbsent(group, ::DebugGroupContents).addFact(name, fact.result())
                    }

                    override fun addToGroup(group: DebugGroup, customRenderer: DebugCustomRenderer) {
                        groups.computeIfAbsent(group, ::DebugGroupContents).addCustomRenderer(customRenderer)
                    }
                }

                val level = level

                for (id in visibleEntries) {
                    val entry = getEntry(id)

                    entry?.display(displayer, level, getClientChunk(), getServerChunk())
                }

                val miscContents = groups[DebugGroup.MISC]

                if (miscContents != null) {
                    groups.remove(DebugGroup.MISC)
                    groups[DebugGroup.MISC] = miscContents
                }

                if (minecraft.debugEntries?.isOverlayVisible() == true) {
                    val hasServer = minecraft.singleplayerServer != null
                    val keyDebugModifier: KeyMapping = PlatformKeyBindings.keyDebugModifier.value

                    displayer.addToGroup(
                        DebugGroup.HELP, ("Debug charts: " + formatChart(
                            keyDebugModifier,
                            PlatformKeyBindings.keyDebugFpsCharts.value,
                            if (hasServer) "fps + tps" else "fps",
                            renderFpsCharts
                        ) + ";")
                    )

                    displayer.addToGroup(
                        DebugGroup.HELP, (formatChart(
                            keyDebugModifier,
                            PlatformKeyBindings.keyDebugNetworkCharts.value,
                            if (!minecraft.isLocalServer) "Bandwidth + Ping" else "Ping",
                            renderNetworkCharts
                        ))
                    )

                    displayer.addToGroup(
                        DebugGroup.HELP, "To edit: press " + formatKeybind(
                            keyDebugModifier, PlatformKeyBindings.keyDebugDebugOptions.value
                        )
                    )
                }

                val window = minecraft.window
                val standardGuiScale = window.guiScale

                graphics.pose().pushPose()

                val scaledScreenWidth: Int
                val scaledScreenHeight: Int

                if (standardGuiScale < standardGuiScale && standardGuiScale > 0) {
                    graphics.pose().scale(
                        (standardGuiScale.toFloat() / standardGuiScale).toFloat(),
                        (standardGuiScale.toFloat() / standardGuiScale).toFloat(),
                        1f
                    )

                    scaledScreenWidth = (window.width / standardGuiScale).toInt()
                    scaledScreenHeight = (window.height / standardGuiScale).toInt()
                } else {
                    scaledScreenWidth = graphics.guiWidth()
                    scaledScreenHeight = graphics.guiHeight()
                }

                leftColumn.newFrame()
                rightColumn.newFrame()

                if (leftPriority.lines.isNotEmpty()) {
                    leftColumn.add(leftPriority, graphics, font, scaledScreenWidth)
                }

                if (rightPriority.lines.isNotEmpty()) {
                    rightColumn.add(rightPriority, graphics, font, scaledScreenWidth)
                }

                groups.values.removeIf { it.lines.isEmpty() && it.facts.isEmpty() }

                for (group in leftColumn.previousGroups) {
                    if (!leftColumn.isFull(scaledScreenHeight)) {
                        val contents = groups.remove(group)

                        if (contents != null) {
                            leftColumn.add(contents, graphics, font, scaledScreenWidth)
                        }
                    }
                }

                for (group in rightColumn.previousGroups) {
                    if (!rightColumn.isFull(scaledScreenHeight)) {
                        val contents = groups.remove(group)

                        if (contents != null) {
                            rightColumn.add(contents, graphics, font, scaledScreenWidth)
                        }
                    }
                }

                val iter = groups.values.iterator()

                while (iter.hasNext()) {
                    val contents = iter.next()
                    val preferred = contents.group.preferredSide

                    if (preferred != null) {
                        if (preferred == ScreenSide.LEFT && !leftColumn.isFull(scaledScreenHeight)) {
                            leftColumn.add(contents, graphics, font, scaledScreenWidth)
                            iter.remove()
                        } else if (preferred == ScreenSide.RIGHT && !rightColumn.isFull(scaledScreenHeight)) {
                            rightColumn.add(contents, graphics, font, scaledScreenWidth)
                            iter.remove()
                        }
                    }
                }

                for (contents in groups.values) {
                    if (leftColumn.heightSoFar < rightColumn.heightSoFar && !leftColumn.isFull(scaledScreenHeight)) {
                        leftColumn.add(contents, graphics, font, scaledScreenWidth)
                    } else {
                        rightColumn.add(contents, graphics, font, scaledScreenWidth)
                    }
                }

                graphics.pose().popPose()
            }
        }
    }

    private val serverLevel: ServerLevel?
        get() {
            if (minecraft.level == null) {
                return null
            }

            val server = minecraft.singleplayerServer
            return server?.getLevel(minecraft.level!!.dimension())
        }

    private val level: Level?
        get() = if (minecraft.level == null) null
        else DataFixUtils.orElse(
            Optional
                .ofNullable(minecraft.singleplayerServer)
                .flatMap { s -> Optional.ofNullable(s.getLevel(minecraft.level!!.dimension())) }, minecraft.level
        )

    private fun getServerChunk(): LevelChunk? {
        val lastPos = lastPos

        if (minecraft.level != null && lastPos != null) {
            if (serverChunk == null) {
                val level = serverLevel ?: return null

                serverChunk =
                    level.chunkSource
                        .getChunkFuture(lastPos.x, lastPos.z, ChunkStatus.FULL, false)
                        .thenApply { it.orElse(null) as LevelChunk? }
            }

            return serverChunk!!.getNow(null)
        } else {
            return null
        }
    }

    private fun getClientChunk(): LevelChunk? {
        val lastPos = lastPos

        if (minecraft.level != null && lastPos != null) {
            if (clientChunk == null) {
                clientChunk = minecraft.level!!.getChunk(lastPos.x, lastPos.z)
            }

            return clientChunk
        } else {
            return null
        }
    }

    fun showDebugScreen(): Boolean {
        val entries: DebugScreenEntryList = minecraft.debugEntries ?: return false

        return (entries.isOverlayVisible() || !entries.getCurrentlyEnabled().isEmpty())
    }

    fun logFrameDuration(frameDuration: Long) {
        frameTimeLogger.logSample(frameDuration)
    }

    fun logRemoteSample(sample: LongArray, type: RemoteDebugSampleType) {
        val logger = remoteSupportingLoggers[type]

        logger?.logFullSample(sample)
    }

    fun logRemoteSample(sample: LongArray, type: net.minecraft.util.debugchart.RemoteDebugSampleType) = logRemoteSample(
        sample, when (type) {
            net.minecraft.util.debugchart.RemoteDebugSampleType.TICK_TIME -> RemoteDebugSampleType.TICK_TIME
        }
    )

    fun reset() {
        tickTimeLogger.reset()
        pingLogger.reset()
        bandwidthLogger.reset()
    }

    companion object {
        private const val MARGIN_RIGHT = 2
        private const val MARGIN_LEFT = 2
        private const val MARGIN_TOP = 2

        private fun formatChart(
            keyDebugModifier: KeyMapping, keybind: KeyMapping, name: String?, status: Boolean
        ): String = formatKeybind(keyDebugModifier, keybind) + " " + name + " " + (if (status) "visible" else "hidden")

        private fun formatKeybind(keyDebugModifier: KeyMapping, keybind: KeyMapping): String {
            return ("[" + (if (keyDebugModifier.isUnbound) "" else keyDebugModifier.translatedKeyMessage.string + "+") + keybind.translatedKeyMessage.string + "]")
        }
    }
}