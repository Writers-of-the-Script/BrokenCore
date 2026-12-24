package net.thebrokenscript.brokencore.fabric

import com.mojang.serialization.Codec
import com.mojang.serialization.Dynamic
import com.mojang.serialization.codecs.PrimitiveCodec
import io.netty.buffer.ByteBuf
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget
import net.fabricmc.fabric.impl.attachment.AttachmentRegistryImpl
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl
import net.minecraft.core.HolderLookup
import net.minecraft.core.RegistryAccess
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.data.BlockEntityDataAttachment
import net.thebrokenscript.brokencore.api.data.ChunkDataAttachment
import net.thebrokenscript.brokencore.api.data.EntityDataAttachment
import net.thebrokenscript.brokencore.api.data.LevelDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable
import net.thebrokenscript.brokencore.api.dsl.CURRENT_SERVER
import net.thebrokenscript.brokencore.api.platform.PlatformAttachments
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter

@Suppress("UnstableApiUsage")
class PlatformAttachmentsImpl : PlatformAttachments {

    override fun <T : NbtSerializable> registerEntity(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): EntityDataAttachment<T> =
        EntityDataAttachmentImpl(
            AttachmentRegistryImpl
                .builder<NbtSerializableWrapper<T>>()
                .initializer { NbtSerializableWrapper(ctor()) }
                .persistent(nbtSerializableCodec(ctor))
                .copyOnDeath()
                .syncWith(sync)
                .buildAndRegister(reg.id(id))
        )
    override fun <T : NbtSerializable> registerChunk(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): ChunkDataAttachment<T> =
        ChunkDataAttachmentImpl(
            AttachmentRegistryImpl
                .builder<NbtSerializableWrapper<T>>()
                .initializer { NbtSerializableWrapper(ctor()) }
                .persistent(nbtSerializableCodec(ctor))
                .copyOnDeath()
                .syncWith(sync)
                .buildAndRegister(reg.id(id))
        )
    override fun <T : NbtSerializable> registerBlockEntity(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): BlockEntityDataAttachment<T> =
        BlockEntityDataAttachmentImpl(
            AttachmentRegistryImpl
                .builder<NbtSerializableWrapper<T>>()
                .initializer { NbtSerializableWrapper(ctor()) }
                .persistent(nbtSerializableCodec(ctor))
                .copyOnDeath()
                .syncWith(sync)
                .buildAndRegister(reg.id(id))
        )
    override fun <T : NbtSerializable> registerLevel(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>?, ctor: () -> T): LevelDataAttachment<T> =
        LevelDataAttachmentImpl(
            AttachmentRegistryImpl
                .builder<NbtSerializableWrapper<T>>()
                .initializer { NbtSerializableWrapper(ctor()) }
                .persistent(nbtSerializableCodec(ctor))
                .copyOnDeath()
                .syncWith(sync)
                .buildAndRegister(reg.id(id))
        )
    override fun getPersistentChunkData(chunk: ChunkAccess): CompoundTag =
        CompoundTag().apply {
            val c = (chunk as AttachmentTargetImpl)
            c.fabric_writeAttachmentsToNbt(this, chunk.fabric_getDynamicRegistryManager())
        }

    override fun getPersistentEntityData(entity: Entity): CompoundTag = entity.customData
    override fun getPersistentLevelData(level: Level): CompoundTag = CompoundTag().apply {
        val c = (level as AttachmentTargetImpl)
        c.fabric_writeAttachmentsToNbt(this, level.registryAccess())
    }
    override fun getPersistentBlockEntityData(blockEntity: BlockEntity) = CompoundTag().apply {
        val c = (blockEntity as AttachmentTargetImpl)
        val level = blockEntity.level ?: return@apply
        c.fabric_writeAttachmentsToNbt(this, level.registryAccess())
    }

    private fun <T : NbtSerializable> nbtSerializableCodec(ctor: () -> T): Codec<NbtSerializableWrapper<T>> =
        Codec.PASSTHROUGH.xmap(
            { dynamic ->
                val tag = dynamic.convert(NbtOps.INSTANCE).value
                NbtSerializableWrapper(ctor()).also { it.deserializeNBT(registries(), tag) }
            },
            { wrapper -> Dynamic(NbtOps.INSTANCE, wrapper.serializeNBT(registries())) }
        )
    private class SyncHandler<T: NbtSerializable>(val converter: ByteArrayConverter<T>) : StreamCodec<ByteBuf, NbtSerializableWrapper<T>> {
        override fun decode(obj: ByteBuf) = NbtSerializableWrapper(
            converter.fromBytes(ByteArray(512).apply { obj.readBytes(this) }
        ))

        override fun encode(obj: ByteBuf, object2: NbtSerializableWrapper<T>) {
            obj.writeBytes(converter.toBytes(object2.inner))
        }

    }
    fun <T: NbtSerializable> AttachmentRegistry.Builder<NbtSerializableWrapper<T>>.syncWith(converter: ByteArrayConverter<T>?): AttachmentRegistry.Builder<NbtSerializableWrapper<T>> {
        converter?.let {
            syncWith(SyncHandler(it)) { target, _ ->
                needsSyncing.remove(target)
            }
        }
        return this
    }
    private fun registries(): HolderLookup.Provider =
        CURRENT_SERVER?.registryAccess() ?: RegistryAccess.EMPTY
    companion object {
        @JvmSynthetic internal val needsSyncing = hashSetOf<AttachmentTarget>()

    }
}