package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.attachment.v1.AttachmentType
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.thebrokenscript.brokencore.api.data.BlockEntityDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

@Suppress("UnstableApiUsage")
class BlockEntityDataAttachmentImpl<T : NbtSerializable>(private val inner: AttachmentType<NbtSerializableWrapper<T>>) :
    BlockEntityDataAttachment<T> {
    override fun get(blockEntity: BlockEntity): T = blockEntity.getAttachedOrCreate(inner).inner
    override fun set(blockEntity: BlockEntity, value: T): Unit = run { blockEntity.setAttached(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(blockEntity: BlockEntity): T? = blockEntity.getAttached(inner)?.inner
    override fun sync(blockEntity: BlockEntity) {
        PlatformAttachmentsImpl.needsSyncing.add(blockEntity)
    }
}