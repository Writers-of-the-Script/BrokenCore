package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

class LivingRoom(shape: VoxelShape?, pois: HashMap<String, List<RoomPoi>>) : AbstractRoom(shape, pois) {
    override val type = RoomType.LIVING_ROOM
    val hasCouch = pois.keys.contains("couch")
    val hasTable = pois.keys.contains("table")
    constructor(tag: CompoundTag) : this(getShape(tag), getPois(tag))


}