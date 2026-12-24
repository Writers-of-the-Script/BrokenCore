package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi

class CraftingRoom(shape: VoxelShape?, pois: HashMap<String, List<RoomPoi>>) : AbstractRoom(shape, pois) {
    override val type = RoomType.CRAFTING
    val hasFurnace = pois.keys.contains("furnace")
    val hasSmoker = pois.keys.contains("smoker")
    val hasContainer = pois.keys.contains("container")
    val hasCauldron = pois.keys.contains("cauldron")
    val hasBlastFurnace = pois.keys.contains("blast_furnace")
    val hasAnvil = pois.keys.contains("anvil")
    val hasGrindstone = pois.keys.contains("grindstone")
    val hasEnchantingTable = pois.keys.contains("enchanting_table")
    val hasLoom = pois.keys.contains("loom")
    val hasSmithingTable = pois.keys.contains("smithing_table")
    val hasStonecutter = pois.keys.contains("stonecutter")
    val hasCartographyTable = pois.keys.contains("cartography_table")
    val hasBrewingStand = pois.keys.contains("brewing_stand")

    constructor(tag: CompoundTag) : this(getShape(tag), getPois(tag))


}