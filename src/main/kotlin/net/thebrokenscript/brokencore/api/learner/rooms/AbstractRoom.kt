package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.Tag
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.api.util.nbt.VoxelShapeTag

abstract class AbstractRoom(val shape: VoxelShape?, val pois: HashMap<String, List<RoomPoi>>) {
    abstract val type: RoomType
    open fun toNbt(): CompoundTag {
        val compound = CompoundTag()
        val poiCompound = CompoundTag()
        val shape = VoxelShapeTag(shape ?: Shapes.empty())
        pois.forEach { entry ->
            val list = ListTag()
            entry.value.forEach {
                list.add(it.toNbt())
            }
            poiCompound.put(entry.key, list)
        }
        compound.put("shape", shape)
        compound.putInt("type", type.ordinal)
        compound.put("pois", poiCompound)
        return compound
    }
    companion object {
        internal fun getShape(tag: CompoundTag): VoxelShape? {
            val longs = tag.getLongArray("shape")
            if (longs.size < 6) return null
            return VoxelShapeTag(longs).shape
        }
        internal fun getPois(tag: CompoundTag) = HashMap(buildMap {
            val compound = tag.getCompound("pois")
            for (string in compound.allKeys) {
                val shapes = compound.getList(string, Tag.TAG_COMPOUND.toInt())
                put(string, buildList {
                    shapes.forEach {
                        val shape = VoxelShapeTag((it as CompoundTag ).getLongArray("shape")).shape

                        val pos = NbtUtils.readBlockPos(it, "pos").get()
                        val type = it.getString("type")
                        add(RoomPoi(shape, pos, type))
                    }
                })
            }
        })
        fun fromNbt(tag: CompoundTag) = RoomType.entries[tag.getInt("type")].ctor(tag)
    }


}