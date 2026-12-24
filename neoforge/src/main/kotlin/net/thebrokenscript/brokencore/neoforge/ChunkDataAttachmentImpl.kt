package net.thebrokenscript.brokencore.neoforge

import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.LevelChunk
import net.neoforged.neoforge.attachment.AttachmentType
import net.thebrokenscript.brokencore.api.data.ChunkDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

class ChunkDataAttachmentImpl<T : NbtSerializable>(private val inner: () -> AttachmentType<NbtSerializableWrapper<T>>) :
    ChunkDataAttachment<T> {
    override fun get(chunk: ChunkAccess): T = chunk.getData(inner).inner
    override fun set(chunk: ChunkAccess, value: T): Unit = run { chunk.setData(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(chunk: ChunkAccess): T? = chunk.getExistingData(inner()).orElse(null)?.inner
    override fun sync(chunk: ChunkAccess) = chunk.syncData(inner)
}