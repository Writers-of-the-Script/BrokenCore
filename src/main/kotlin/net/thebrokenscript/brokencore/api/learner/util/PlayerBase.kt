package net.thebrokenscript.brokencore.api.learner.util

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.data.NbtSerializable
import net.thebrokenscript.brokencore.api.debug.Debuggable
import net.thebrokenscript.brokencore.api.debug.renderer.DebugTextDisplay
import net.thebrokenscript.brokencore.api.dsl.blockPos
import net.thebrokenscript.brokencore.api.dsl.randomBlockPos
import net.thebrokenscript.brokencore.api.dsl.randomBottomBlockPos
import net.thebrokenscript.brokencore.api.dsl.renderLines
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.api.learner.rooms.*
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

class PlayerBase(rooms: List<AbstractRoom> = listOf()) : NbtSerializable, Debuggable {
    override val category = "player_base"
    override fun tickDebug() {}
    var rooms: List<AbstractRoom> = rooms; private set
    override fun renderDebug(
        poseStack: PoseStack,
        buffer: MultiBufferSource
    ) {
        rooms.forEachIndexed { index, room ->
            val r = Random(index + 1).nextFloat()
            val g = Random(index + 2).nextFloat()
            val b = Random(index + 3).nextFloat()
            room.shape?.renderLines(buffer, poseStack, r, g, b)
            room.pois.forEach { poiType ->
                poiType.value.forEach { poi ->
                    poi.shape.renderLines(buffer, poseStack, 1f,1f,1f)
                    DebugTextDisplay.render(poiType.key,
                        Vec3(poi.pos.x.toDouble(), poi.pos.y.toDouble(), poi.pos.z.toDouble()), buffer, poseStack, 1f, 1f, 1f)
                }
            }
        }
    }


    /**
     * returns the center position of a room null if no rooms are present
     */
    fun randomRoomCenter(): BlockPos? {
        if (rooms.isEmpty()) return null
        val shape = rooms.random().shape
        if (shape?.isEmpty == true) return null
        return shape?.bounds()?.center?.blockPos
    }

    /**
     * returns null if no air is found or maximum attempts are exceeded
     */
    fun randomBottomPos(level: Level): BlockPos? {
        if (rooms.isEmpty()) return null
        repeat(256) {
            val pos = rooms.random().shape?.randomBottomBlockPos()
            pos?.let {
                if (level.getBlockState(it).isAir) {
                    return pos
                }
            }
        }
        return null
    }
    /**
     * returns null if no air is found or maximum attempts are exceeded
     */
    fun randomPos(level: Level): BlockPos? {
        repeat(256) {
            val pos = rooms.random().shape?.randomBlockPos()
            pos?.let {
                if (level.getBlockState(it).isAir) {
                    return pos
                }
            }
        }
        return null
    }
    fun toNbt(): ListTag {
        val list = ListTag()
        for (room in rooms) {
            list.add(room.toNbt())
        }
        return list
    }

    fun forEachBedroom(consumer: (Bedroom) -> Unit) = rooms.forEach { if (it is Bedroom) consumer(it)}
    fun forEachKitchen(consumer: (Kitchen) -> Unit) = rooms.forEach { if (it is Kitchen) consumer(it)}
    fun forEachEmptyRoom(consumer: (EmptyRoom) -> Unit) = rooms.forEach { if (it is EmptyRoom) consumer(it)}
    fun forEachGenericRoom(consumer: (GenericRoom) -> Unit) = rooms.forEach { if (it is GenericRoom) consumer(it)}
    fun forEachStorageRoom(consumer: (StorageRoom) -> Unit) = rooms.forEach { if (it is StorageRoom) consumer(it)}
    fun forEachLivingRoom(consumer: (LivingRoom) -> Unit) = rooms.forEach { if (it is LivingRoom) consumer(it)}
    fun forEachCraftingRoom(consumer: (CraftingRoom) -> Unit) = rooms.forEach { if (it is CraftingRoom) consumer(it)}
    fun forEachRoom(consumer: (AbstractRoom) -> Unit) = rooms.forEach { consumer(it)}
    fun forEachPoi(consumer: (name: String, poi: RoomPoi) -> Unit) = rooms.forEach {
        it.pois.forEach { (string, pois) ->
            for (poi in pois) {

                consumer(string, poi)
            }
        }

    }

    override fun serializeNbt(provider: HolderLookup.Provider) = toNbt()

    override fun deserializeNbt(provider: HolderLookup.Provider, tag: Tag) {
        rooms = fromNbt(tag as ListTag).rooms
    }

    companion object {
        val baseObjects = hashMapOf<UUID, PlayerBase>()
        internal val clientBaseObjects = ConcurrentHashMap<UUID, PlayerBase>()
        @Volatile
        internal var clientBaseObjectDisplay: UUID? = null


        fun fromNbt(listTag: ListTag): PlayerBase {
            val list = buildList {
                listTag.forEach {
                    add(AbstractRoom.fromNbt(it as CompoundTag))
                }
            }
            return PlayerBase(list)
        }

        /**
         * @param pos position to start the scan at
         * @param level dimension to start the scan in
         * @param callback provides a finalized player base on completion
         * @return [UnfinalizedPlayerBase] (ensure you are calling the [UnfinalizedPlayerBase.tick] function to actually progress the scanning process)
         */
        fun scanAt(pos: BlockPos, level: Level, callback: (finalized: PlayerBase) -> Unit): UnfinalizedPlayerBase {
            return scanAt(pos, level, 32, 512, 10, callback)
        }
        /**
         * @param pos position to start the scan at
         * @param level dimension to start the scan in
         * @param floodFillRecursionDepth effectively the Manhattan/taxicab distance in which the scan can travel from [pos]
         * @param maxFlooderUpdatesPerTick how many blocks can be scanned per tick
         * @param minFlooderUpdatesForRecursionIncrement each tick a counter is set to 0 then incremented by the amount of active "flooders"
         * if this number is greater than provided minimum value the counter handling [floodFillRecursionDepth] is incremented
         * the idea behind this is to effectively exclude small rooms or hallways from the recursion calculation to prevent a player from building a
         * long hallway to circumvent this system if the minimum value is greater than or equal to [floodFillRecursionDepth] it effectively does nothing
         * @param callback provides a finalized player base on completion
         * @return [UnfinalizedPlayerBase] (ensure you are calling the [UnfinalizedPlayerBase.tick] function to actually progress the scanning process)
         */
        fun scanAt(pos: BlockPos, level: Level, floodFillRecursionDepth: Int, maxFlooderUpdatesPerTick: Int, minFlooderUpdatesForRecursionIncrement: Int, callback: (finalized: PlayerBase) -> Unit): UnfinalizedPlayerBase {
            return UnfinalizedPlayerBase(pos, level, floodFillRecursionDepth, maxFlooderUpdatesPerTick, minFlooderUpdatesForRecursionIncrement, callback)
        }
    }
}