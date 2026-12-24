package net.thebrokenscript.brokencore.api.learner.util

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.debug.Debuggable

class UnfinalizedPlayerBase internal constructor(
    pos: BlockPos,
    private val level: Level,
    floodFillRecursionDepth: Int,
    maxFlooderUpdatesPerTick: Int,
    minFlooderUpdatesForRecursionIncrement: Int,
    callback: (finalized: PlayerBase) -> Unit
) : Debuggable {

    @Volatile
    private var ticking: Debuggable? = FloodFillRoomDetector(
        level, pos, floodFillRecursionDepth, maxFlooderUpdatesPerTick, minFlooderUpdatesForRecursionIncrement,
        callback = { shapes ->
            val scanner = RoomMeaningScanner(shapes, level, SCANNER_UPDATES_PER_TICK) { base ->
                step++
                callback(base)
            }
            this.ticking = scanner
            step++
        }
    )

    @Volatile
    private var step: Int = 0
    val done get() = step == 2
    override val category = "player_base"

    override fun tickDebug() {
        val serverLevel = level as? ServerLevel
        if (serverLevel == null || serverLevel.server.isSameThread) {
            tick()
        }
    }

    override fun renderDebug(
        poseStack: PoseStack,
        buffer: MultiBufferSource
    ) {
        if (step < 2) ticking?.renderDebug(poseStack, buffer)
    }

    fun tick() {
        when (step) {
            0 -> (ticking as FloodFillRoomDetector).tick()
            1 -> (ticking as RoomMeaningScanner).tick()
        }
    }

    private companion object {
        const val SCANNER_UPDATES_PER_TICK = 2048
    }
}