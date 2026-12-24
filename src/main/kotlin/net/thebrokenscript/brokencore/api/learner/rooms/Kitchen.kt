package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

class Kitchen(shape: VoxelShape?, pois: HashMap<String, List<RoomPoi>>) : AbstractRoom(shape, pois) {
    override val type = RoomType.KITCHEN
    val hasStove = pois.keys.contains("stove")
    val hasSink = pois.keys.contains("cauldron")
    val hasCounter = pois.keys.contains("counter")
    constructor(tag: CompoundTag) : this(getShape(tag), getPois(tag))


}