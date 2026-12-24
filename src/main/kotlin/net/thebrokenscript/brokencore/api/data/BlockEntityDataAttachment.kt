package net.thebrokenscript.brokencore.api.data

import net.minecraft.world.level.block.entity.BlockEntity

interface BlockEntityDataAttachment<T> {
    fun get(blockEntity: BlockEntity): T
    fun set(blockEntity: BlockEntity, value: T & Any)
    fun getOrNull(blockEntity: BlockEntity): T?
    fun sync(blockEntity: BlockEntity)
}
