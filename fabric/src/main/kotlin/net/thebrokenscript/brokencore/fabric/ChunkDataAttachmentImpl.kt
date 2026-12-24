package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.attachment.v1.AttachmentType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.data.ChunkDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

@Suppress("UnstableApiUsage")
class ChunkDataAttachmentImpl<T : NbtSerializable>(private val inner: AttachmentType<NbtSerializableWrapper<T>>) :
    ChunkDataAttachment<T> {
    override fun get(chunk: ChunkAccess): T = chunk.getAttachedOrCreate(inner).inner
    override fun set(chunk: ChunkAccess, value: T): Unit = run { chunk.setAttached(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(chunk: ChunkAccess): T? = chunk.getAttached(inner)?.inner
    override fun sync(chunk: ChunkAccess) {
        PlatformAttachmentsImpl.needsSyncing.add(chunk)
    }
}