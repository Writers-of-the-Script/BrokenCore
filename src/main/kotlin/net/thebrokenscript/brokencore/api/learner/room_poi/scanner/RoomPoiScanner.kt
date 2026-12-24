package net.thebrokenscript.brokencore.api.learner.room_poi.scanner

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

/**
 * Base class for a room poi scanner it is recommended you only extend this class on objects.
 * In the case of use from java, a class with a private constructor and a single static field with the instance of the extending class.
 * [net.thebrokenscript.brokencore.impl.ForceRuntimeInit] is recommended to be used on the instance, java or kotlin.
 */
abstract class RoomPoiScanner {
    /**
     * @return whether to start scanning at this position
     */
    abstract fun trigger(blockPos: BlockPos, state: BlockState, level: Level): Boolean

    /**
     * @param skipPositions positions to skip if the scanner encounters them, provided positions are permanent for any future scanners.
     */
    abstract fun scan(blockPos: BlockPos, state: BlockState, level: Level, skipPositions: HashSet<BlockPos>): RoomPoi

    final override fun hashCode() = this::class.hashCode()

    final override fun equals(other: Any?) = javaClass == other?.javaClass

    init {
        scanners.add(this)
    }

    companion object {
        internal val scanners = HashSet<RoomPoiScanner>()
    }
}