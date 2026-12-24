package net.thebrokenscript.brokencore.api.learner.room_poi

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.dsl.putVoxelShape

/**
 * Holder class for room pois
 */
class RoomPoi(val shape: VoxelShape, val pos: BlockPos, val subtype: String) {
    fun toNbt(): CompoundTag {
        val tag = CompoundTag()
        tag.putVoxelShape("shape", shape)
        tag.put("pos", NbtUtils.writeBlockPos(pos))
        tag.putString("subtype", subtype)
        return tag
    }
}