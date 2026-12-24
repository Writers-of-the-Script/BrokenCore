package net.thebrokenscript.brokencore.api.learner.rooms

import net.minecraft.nbt.CompoundTag

enum class RoomType(val ctor: (tag: CompoundTag) -> AbstractRoom) {
    EMPTY(::EmptyRoom),
    LIVING_ROOM(::LivingRoom),
    CRAFTING(::CraftingRoom),
    GENERIC(::GenericRoom),
    KITCHEN(::Kitchen),
    STORAGE(::StorageRoom),
    BEDROOM(::Bedroom),
}