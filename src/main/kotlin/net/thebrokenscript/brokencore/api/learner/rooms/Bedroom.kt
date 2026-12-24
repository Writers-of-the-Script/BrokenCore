package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

class Bedroom(shape: VoxelShape?, pois: HashMap<String, List<RoomPoi>>) : AbstractRoom(shape, pois) {
    override val type = RoomType.LIVING_ROOM
    val hasBed = pois.keys.contains("bed")
    val hasNightStand = pois.keys.contains("nightstand")
    val hasDresser = pois.keys.contains("dresser")
    constructor(tag: CompoundTag) : this(getShape(tag), getPois(tag))


}