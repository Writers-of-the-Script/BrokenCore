package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

class EmptyRoom(shape: VoxelShape?) : AbstractRoom(shape, hashMapOf()) {
    override val type = RoomType.EMPTY
    constructor(tag: CompoundTag) : this(getShape(tag))


}