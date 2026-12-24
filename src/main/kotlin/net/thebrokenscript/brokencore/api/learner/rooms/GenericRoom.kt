package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

class GenericRoom(shape: VoxelShape?, pois: HashMap<String, List<RoomPoi>>) : AbstractRoom(shape, pois) {
    override val type = RoomType.GENERIC

    constructor(tag: CompoundTag) : this(getShape(tag), getPois(tag))
}