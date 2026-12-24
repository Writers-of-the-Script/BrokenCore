package net.thebrokenscript.brokencore.neoforge

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.chunk.ChunkAccess
import net.neoforged.neoforge.attachment.AttachmentSyncHandler
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.attachment.IAttachmentHolder
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.thebrokenscript.brokencore.api.data.*
import net.thebrokenscript.brokencore.api.platform.PlatformAttachments
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import java.util.function.Supplier

class PlatformAttachmentsImpl : PlatformAttachments {
    override fun <T : NbtSerializable> registerEntity(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): EntityDataAttachment<T> =
        EntityDataAttachmentImpl(reg.generic(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, id) {
            AttachmentType.serializable(Supplier { NbtSerializableWrapper(ctor()) }).copyOnDeath().sync(sync).build()
        }::get)
    override fun <T : NbtSerializable> registerChunk(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): ChunkDataAttachment<T> =
        ChunkDataAttachmentImpl(reg.generic(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, id) {
            AttachmentType.serializable(Supplier { NbtSerializableWrapper(ctor()) }).copyOnDeath().sync(sync).build()
        }::get)
    override fun <T : NbtSerializable> registerBlockEntity(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): BlockEntityDataAttachment<T> =
        BlockEntityDataAttachmentImpl(reg.generic(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, id) {
            AttachmentType.serializable(Supplier { NbtSerializableWrapper(ctor()) }).copyOnDeath().sync(sync).build()
        }::get)
    override fun <T : NbtSerializable> registerLevel(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): LevelDataAttachment<T> =
        LevelDataAttachmentImpl(reg.generic(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, id) {
            AttachmentType.serializable(Supplier { NbtSerializableWrapper(ctor()) }).copyOnDeath().sync(sync).build()
        }::get)
    override fun getPersistentEntityData(entity: Entity): CompoundTag = entity.persistentData
    @Suppress("UnstableApiUsage")
    override fun getPersistentChunkData(chunk: ChunkAccess): CompoundTag = chunk.level?.let {
        chunk.writeAttachmentsToNBT(
            it.registryAccess()
        ) ?: CompoundTag()
    } ?: CompoundTag()

    override fun getPersistentBlockEntityData(blockEntity: BlockEntity): CompoundTag = blockEntity.level?.let {
        blockEntity.serializeAttachments(
            it.registryAccess()
        ) ?: CompoundTag()
    } ?: CompoundTag()

    override fun getPersistentLevelData(level: Level) = level.serializeAttachments(
        level.registryAccess()
    ) ?: CompoundTag()
    private class SyncHandler<T: NbtSerializable>(val converter: ByteArrayConverter<T>) : AttachmentSyncHandler<NbtSerializableWrapper<T>> {
        override fun write(p0: RegistryFriendlyByteBuf, p1: NbtSerializableWrapper<T>, p2: Boolean) {
            p0.writeByteArray(converter.toBytes(p1.inner))
        }
        override fun read(
            p0: IAttachmentHolder,
            p1: RegistryFriendlyByteBuf,
            p2: NbtSerializableWrapper<T>?
        ) = NbtSerializableWrapper(converter.fromBytes(p1.readByteArray()))
    }

    fun <T: NbtSerializable> AttachmentType.Builder<NbtSerializableWrapper<T>>.sync(converter: ByteArrayConverter<T>?): AttachmentType.Builder<NbtSerializableWrapper<T>> {
        converter?.let {
            sync(SyncHandler(it))
        }
        return this
    }
}