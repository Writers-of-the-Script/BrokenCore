package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

class StorageRoom(shape: VoxelShape?, pois: HashMap<String, List<RoomPoi>>) : AbstractRoom(shape, pois) {
    override val type = RoomType.STORAGE
    val containerCount = pois["container"]?.size ?: 0
    fun forEachContainer(level: Level, consumer: (BaseContainerBlockEntity) -> Unit) {
        for (entry in pois) {
            for (poi in entry.value) {
                val ent = level.getBlockEntity(poi.pos) ?: continue
                if (ent is BaseContainerBlockEntity) consumer(ent)
            }
        }
    }
    constructor(tag: CompoundTag) : this(getShape(tag), getPois(tag))
}