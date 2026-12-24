package net.thebrokenscript.brokencore.api.learner.util

import com.mojang.blaze3d.vertex.PoseStack
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.block.state.properties.SlabType
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.Shapes.box
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.debug.Debuggable
import net.thebrokenscript.brokencore.api.debug.renderer.DebugBoxOutline
import net.thebrokenscript.brokencore.api.dsl.renderLines
import net.thebrokenscript.brokencore.impl.BrokenCore.LOGGER
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.min
import kotlin.random.Random

class FloodFillRoomDetector(
    private val level: Level,
    private val startPos: BlockPos,
    val maxRecursionDepth: Int = 64,
    val maxFlooderUpdatesPerTick: Int = 512,
    val minFlooderUpdatesForRecursionIncrement: Int = 10,
    val maxBlocksPerRoom: Int = 8192,
    val maxTotalRooms: Int = 32,
    val minRoomVolume: Int = 12,
    val minRoomColumns: Int = 4,
    val maxNanosPerTick: Long = 1_000_000,
    val maxVisitedPositions: Int = 20_000,
    val maxDoorRayLength: Int = 64,
    val callback: (shape: List<VoxelShape>) -> Unit,
    private val statePredicate: (neighborState: BlockState, state: BlockState, dir: Direction, pos: BlockPos, neighborPos: BlockPos, level: Level) -> Boolean = ::defaultPredicate,
) : Debuggable {
    override val category = "floodfill"

    private var debug = false
    private var shapes = mutableListOf<VoxelShape>()

    private val roomBlocks = hashMapOf<BlockPos, LongOpenHashSet>()

    private val floodersNeedingUpdates = ArrayDeque<Flooder>()
    private val nextFloodersNeedingUpdates = ArrayDeque<Flooder>()
    private val flooders: MutableSet<Flooder> = Collections.newSetFromMap(IdentityHashMap())
    private val positions = LongOpenHashSet()

    private var recursionDepth = 0
    private var layerSize = 0
    private var totalLayers = 0
    private val maxTotalLayers = maxRecursionDepth * 4

    var step = 0; private set

    private var computingAsync = false
    private val stateLock = Any()

    private fun BlockState.isDoorLike(): Boolean = this.block is DoorBlock

    init {
        positions.add(startPos.asLong())
        roomBlocks.getOrPut(startPos) { LongOpenHashSet() }.add(startPos.asLong())
        for (dir in Direction.entries) {
            val flooder = Flooder(startPos.relative(dir), dir.opposite, startPos)
            floodersNeedingUpdates.add(flooder)
            flooders.add(flooder)
        }
    }

    override fun tickDebug() {
        debug = true
        tick()
    }

    override fun renderDebug(
        poseStack: PoseStack,
        buffer: MultiBufferSource
    ) = synchronized(stateLock) {
        if (step < 2) {
            ArrayList(flooders).forEach {
                DebugBoxOutline(AABB(it.pos), 1.0, 1f, 0f, 0f).render(poseStack, buffer)
            }

            var drawn = 0
            for (blocks in roomBlocks.values) {
                val iterator = blocks.iterator()
                while (iterator.hasNext() && drawn < 2000) {
                    val p = BlockPos.of(iterator.nextLong())
                    DebugBoxOutline(AABB(p), 1.0, 0f, 1f, 0f).render(poseStack, buffer)
                    drawn++
                }
            }
        } else if (step == 3) {
            shapes.forEachIndexed { index, shape ->
                val r = Random(index + 1).nextFloat()
                val g = Random(index + 2).nextFloat()
                val b = Random(index + 3).nextFloat()
                shape.renderLines(buffer, poseStack, r, g, b)
            }
        }
    }

    fun tick() {
        when (step) {
            0 -> updateFlooders()
            1 -> {
                if (computingAsync) return
                computingAsync = true
                val keepDebugData = debug

                synchronized(stateLock) {
                    positions.clear()
                    floodersNeedingUpdates.clear()
                    nextFloodersNeedingUpdates.clear()
                    if (!keepDebugData) flooders.clear()
                }

                val snapshot = roomBlocks

                CompletableFuture
                    .supplyAsync({ buildShapes(snapshot) }, backgroundExecutor)
                    .thenAccept { result ->
                        (level as? ServerLevel)?.server?.execute {
                            synchronized(stateLock) {
                                shapes = result.toMutableList()
                                if (!keepDebugData) roomBlocks.clear()
                                step += 1
                            }
                        }
                    }
                    .exceptionally { ex ->
                        LOGGER.error("FloodFillRoomDetector failed building shapes for room at $startPos", ex)
                        (level as? ServerLevel)?.server?.execute {
                            synchronized(stateLock) {
                                shapes = mutableListOf()
                                step += 1
                            }
                        }
                        null
                    }
            }
            2 -> {
                step = 3
                callback(shapes)
            }
        }
    }

    private fun buildShapes(rooms: Map<BlockPos, LongOpenHashSet>): List<VoxelShape> =
        rooms.values.mapNotNull { blocks ->
            if (blocks.size < minRoomVolume) return@mapNotNull null
            val footprint = LongOpenHashSet()
            val boxes = ArrayList<VoxelShape>()
            val iterator = blocks.iterator()
            while (iterator.hasNext()) {
                val l = iterator.nextLong()
                val x = BlockPos.getX(l)
                val y = BlockPos.getY(l)
                val z = BlockPos.getZ(l)
                footprint.add(BlockPos.asLong(x, 0, z))
                if (blocks.contains(BlockPos.asLong(x, y - 1, z))) continue
                var top = y
                while (blocks.contains(BlockPos.asLong(x, top + 1, z))) top++
                boxes += box(x.toDouble(), y.toDouble(), z.toDouble(), x + 1.0, top + 1.0, z + 1.0)
            }
            if (boxes.isEmpty() || footprint.size < minRoomColumns) return@mapNotNull null
            mergeBalanced(boxes).optimize()
        }

    private fun mergeBalanced(boxes: List<VoxelShape>): VoxelShape {
        if (boxes.isEmpty()) return Shapes.empty()
        var current = boxes
        while (current.size > 1) {
            current = current.chunked(2).map {
                if (it.size == 2) Shapes.joinUnoptimized(it[0], it[1], BooleanOp.OR) else it[0]
            }
        }
        return current[0]
    }

    private fun grantNanos(): Long {
        val tick = (level as? ServerLevel)?.server?.tickCount ?: return maxNanosPerTick
        if (tick != budgetTick) {
            budgetTick = tick
            budgetLeft = GLOBAL_NANOS_PER_TICK
        }
        return min(maxNanosPerTick, budgetLeft)
    }

    private fun updateFlooders() = synchronized(stateLock) {
        val grant = grantNanos()
        if (grant > 0) {
            val start = System.nanoTime()
            var processed = 0
            while (processed < maxFlooderUpdatesPerTick && floodersNeedingUpdates.isNotEmpty()) {
                floodersNeedingUpdates.removeLast().propagate()
                processed++
                layerSize++
                if ((processed and 7) == 0 && System.nanoTime() - start >= grant) break
            }
            budgetLeft -= System.nanoTime() - start
        }

        if (floodersNeedingUpdates.isEmpty()) {
            if (layerSize >= minFlooderUpdatesForRecursionIncrement) recursionDepth++
            layerSize = 0
            totalLayers++
            floodersNeedingUpdates.addAll(nextFloodersNeedingUpdates)
            nextFloodersNeedingUpdates.clear()
        }

        if (
            floodersNeedingUpdates.isEmpty() ||
            recursionDepth > maxRecursionDepth ||
            totalLayers > maxTotalLayers ||
            positions.size >= maxVisitedPositions
        ) step += 1
    }

    inner class Flooder(val pos: BlockPos, val prevDir: Direction, val roomPos: BlockPos) {
        private val indoor = !level.canSeeSky(pos)

        init {
            positions.add(pos.asLong())
            if (indoor) roomBlocks.getOrPut(roomPos) { LongOpenHashSet() }.add(pos.asLong())
        }

        fun propagate() {
            if (!indoor || (roomBlocks[roomPos]?.size ?: 0) >= maxBlocksPerRoom) {
                flooders.remove(this)
                return
            }
            val cursor = BlockPos.MutableBlockPos()
            val here = level.getBlockState(pos)
            for (dir in DIRS) {
                if (dir == prevDir) continue
                cursor.setWithOffset(pos, dir)
                if (cursor.asLong() in positions) continue
                if (!level.isLoaded(cursor)) continue
                val state = level.getBlockState(cursor)
                val isDoor = state.isDoorLike()

                if (!isDoor && !statePredicate(state, here, dir, pos, cursor, level)) {
                    spawn(cursor.immutable(), dir.opposite, roomPos)
                } else if (isDoor && dir.axis != Direction.Axis.Y &&
                    state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER
                ) {
                    crossDoor(cursor, dir)
                }
            }
            flooders.remove(this)
        }
    }

    private fun spawn(pos: BlockPos, prevDir: Direction, roomPos: BlockPos) {
        val f = Flooder(pos, prevDir, roomPos)
        nextFloodersNeedingUpdates.add(f)
        flooders.add(f)
    }

    private fun crossDoor(door: BlockPos, dir: Direction) {
        if (roomBlocks.size >= maxTotalRooms) return
        val ray = BlockPos.MutableBlockPos().set(door)
        repeat(maxDoorRayLength) {
            if (!level.isLoaded(ray)) return
            val s = level.getBlockState(ray)
            if (!s.isDoorLike() && !statePredicate(s, s, dir, ray, ray, level)) {
                if (ray.asLong() !in positions) {
                    val entry = ray.immutable()
                    spawn(entry, dir.opposite, entry.relative(dir))
                }
                return
            }
            ray.move(dir)
        }
    }

    @ForceRuntimeInit
    companion object {
        private val backgroundExecutor: ExecutorService =
            Executors.newFixedThreadPool(
                (Runtime.getRuntime().availableProcessors() / 4).coerceIn(2, 4)
            ) { r -> Thread(r, "floodfill-worker").apply { isDaemon = true } }

        private val DIRS = Direction.entries.toTypedArray()

        private const val GLOBAL_NANOS_PER_TICK = 3_000_000L
        private var budgetTick = -1
        private var budgetLeft = 0L

        @Suppress("Unused")
        private fun defaultPredicate(neighborState: BlockState, state: BlockState, dir: Direction, pos: BlockPos, neighborPos: BlockPos, level: Level): Boolean {
            when (neighborState.block) {
                is DoorBlock, is FenceBlock, is IronBarsBlock, is LadderBlock,
                is AbstractFurnaceBlock, is CraftingTableBlock, is CartographyTableBlock, is BarrelBlock -> return false
                is WallBlock -> return true
                is TransparentBlock -> return true
                is SlabBlock -> {
                    return when (dir) {
                        Direction.UP -> true
                        Direction.DOWN -> neighborState.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.TOP
                        else -> false
                    }
                }
            }
            return neighborState.isFaceSturdy(level, neighborPos, dir.opposite)
        }
    }
}