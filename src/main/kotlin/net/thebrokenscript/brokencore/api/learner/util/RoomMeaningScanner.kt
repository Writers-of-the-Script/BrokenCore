package net.thebrokenscript.brokencore.api.learner.util

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.debug.Debuggable
import net.thebrokenscript.brokencore.api.dsl.containsAny
import net.thebrokenscript.brokencore.api.dsl.renderLines
import net.thebrokenscript.brokencore.api.dsl.roundBox
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.api.learner.room_poi.scanner.RoomPoiScanner
import net.thebrokenscript.brokencore.api.learner.room_poi.scanner.UtilityBlockPoiScanner
import net.thebrokenscript.brokencore.api.learner.rooms.*
import net.thebrokenscript.brokencore.api.util.CuboidBlockIterator
import java.util.*

class RoomMeaningScanner(
    private val roomShapes: List<VoxelShape>,
    private val level: Level,
    private val maxUpdatesPerTick: Int,
    private val maxNanosPerTick: Long = 1_000_000,
    private val callback: (PlayerBase) -> Unit
) : Debuggable {

    override val category = "player_base"

    override fun tickDebug() {
        tick()
    }

    override fun renderDebug(
        poseStack: PoseStack,
        buffer: MultiBufferSource
    ) {
        Shapes.create(AABB(pos)).renderLines(buffer, poseStack, 1f, 0f, 0f)
        roomShapes.getOrNull(currentRoomIndex)?.renderLines(buffer, poseStack, 1f, 1f, 1f)
    }

    private var step = 0
    val finished get() = step == 3

    private var currentRoomIndex = -1
    private val boxes = Stack<AABB>()
    private var iter = CuboidBlockIterator(BoundingBox(0, 0, 0, 0, 0, 0))
    private var pos: BlockPos = BlockPos.ZERO

    private val roomShapeMap = hashMapOf<VoxelShape, MutableList<RoomPoi>>()
    private val skipPositions = hashSetOf<BlockPos>()
    private val rooms = mutableListOf<AbstractRoom>()

    init {
        if (!nextRoom()) step = 1
    }

    fun tick() {
        when (step) {
            0 -> iter()
            1 -> assignMeaning()
            2 -> finish()
        }
    }

    private fun assignMeaning() {
        roomShapeMap.forEach { (shape, pois) ->
            rooms.add(getRoomType(shape, pois))
        }
        step += 1
    }

    private fun finish() {
        val base = PlayerBase(rooms.toList())
        callback(base)
        skipPositions.clear()
        roomShapeMap.clear()
        boxes.clear()
        rooms.clear()
        step += 1
    }

    private fun iter() {
        val deadline = System.nanoTime() + maxNanosPerTick
        var updates = 0
        while (step == 0 && updates < maxUpdatesPerTick) {
            val list = roomShapeMap.getOrPut(roomShapes[currentRoomIndex]) { mutableListOf() }
            if (!skipPositions.contains(pos) && level.isLoaded(pos)) {
                val state = level.getBlockState(pos)
                for (scanner in RoomPoiScanner.scanners) {
                    if (scanner.trigger(pos, state, level)) {
                        list.add(scanner.scan(pos, state, level, skipPositions))
                    }
                }
            }
            advance()
            updates++
            if ((updates and 31) == 0 && System.nanoTime() > deadline) break
        }
    }

    private fun advance() {
        if (!iter.finished) {
            pos = iter.next()
            return
        }
        if (boxes.isNotEmpty()) boxes.pop()
        if (boxes.isNotEmpty()) {
            loadTopBox()
        } else if (!nextRoom()) {
            step = 1
        }
    }

    private fun nextRoom(): Boolean {
        skipPositions.clear()
        do {
            currentRoomIndex++
            if (currentRoomIndex >= roomShapes.size) return false
            boxes.addAll(roomShapes[currentRoomIndex].toAabbs())
        } while (boxes.isEmpty())
        loadTopBox()
        return true
    }

    private fun loadTopBox() {
        val box = boxes.peek().roundBox
        iter = CuboidBlockIterator(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())
        pos = iter.startPos
    }

    fun getRoomType(shape: VoxelShape, pois: List<RoomPoi>): AbstractRoom {
        val map = HashMap<String, List<RoomPoi>>()
        pois.groupBy { it.subtype }.forEach { (subtype, list) -> map[subtype] = list }

        val subtypes = pois.map { it.subtype }
        if (map.isEmpty()) return EmptyRoom(shape)
        if ("bed" in subtypes) return Bedroom(shape, map)
        if ("stove" in subtypes) return Kitchen(shape, map)
        if ("chair" in subtypes || "couch" in subtypes && "table" in subtypes) return LivingRoom(shape, map)
        if (subtypes.containsAny(UtilityBlockPoiScanner.utilityBlockNames)) return CraftingRoom(shape, map)
        if (subtypes.containsAny(listOf("barrel", "chest", "double_chest"))) return StorageRoom(shape, map)
        return GenericRoom(shape, map)
    }
}