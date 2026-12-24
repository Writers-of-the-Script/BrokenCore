package net.thebrokenscript.brokencore.neoforge

import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.neoforge.attachment.AttachmentType
import net.thebrokenscript.brokencore.api.data.BlockEntityDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

class BlockEntityDataAttachmentImpl<T : NbtSerializable>(private val inner: () -> AttachmentType<NbtSerializableWrapper<T>>) :
    BlockEntityDataAttachment<T> {
    override fun get(blockEntity: BlockEntity): T = blockEntity.getData(inner).inner
    override fun set(blockEntity: BlockEntity, value: T): Unit = run { blockEntity.setData(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(blockEntity: BlockEntity): T? = blockEntity.getExistingData(inner()).orElse(null)?.inner
    override fun sync(blockEntity: BlockEntity) = blockEntity.syncData(inner)
}