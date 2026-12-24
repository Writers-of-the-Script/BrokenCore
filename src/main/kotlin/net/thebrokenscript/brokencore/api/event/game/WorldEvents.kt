package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkAccess
import net.thebrokenscript.brokencore.api.event.Cancelable
import net.thebrokenscript.brokencore.api.event.GameEvent

object WorldEvents {
    @JvmField
    val PLACE_BLOCK = GameEvent<PlaceBlock>()

    open class PlaceBlock @JvmOverloads constructor(
        val pos: BlockPos,
        val level: LevelAccessor,
        val entity: Entity?,
        val state: BlockState,
        override var canceled: Boolean = false
    ) : Cancelable

    @JvmField
    val REMOVE_BLOCK = GameEvent<RemoveBlock>()

    open class RemoveBlock(
        val pos: BlockPos,
        val level: LevelAccessor,
    )
    @JvmField
    val BREAK_BLOCK = GameEvent<BreakBlock>()

    open class BreakBlock(
        val pos: BlockPos,
        val level: LevelAccessor,
    )
    @JvmField
    val HEIGHTMAP_PRIMING = GameEvent<HeightmapPriming>()

    @JvmField
    val POST_CHUNK_SPAWN_GENERATION = GameEvent<PostChunkSpawn>()

    open class PostChunkSpawn(
        val pos: ChunkPos,
        val level: ChunkAccess,
    )

    open class HeightmapPriming(
        val x: Int,
        val z: Int,
        val level: ChunkAccess,
    )
    @JvmField
    val HEIGHTMAP_RECALCULATION = GameEvent<HeightmapRecalculation>()

    open class HeightmapRecalculation(
        val pos: BlockPos,
        val level: ChunkAccess,
    )

    @JvmField
    val CHUNK_LOAD = GameEvent<ChunkLoad>()

    open class ChunkLoad(
        val level: LevelAccessor,
        val chunk: ChunkAccess,
        val isNewChunk: Boolean,
    )

    @JvmField
    val CHUNK_UNLOAD = GameEvent<ChunkUnload>()

    open class ChunkUnload(
        val level: LevelAccessor,
        val chunk: ChunkAccess,
    )

}