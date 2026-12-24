package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.attachment.v1.AttachmentType
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.chunk.ChunkAccess
import net.thebrokenscript.brokencore.api.data.EntityDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

@Suppress("UnstableApiUsage")
class EntityDataAttachmentImpl<T : NbtSerializable>(private val inner: AttachmentType<NbtSerializableWrapper<T>>) :
    EntityDataAttachment<T> {
    override fun get(entity: Entity): T = entity.getAttachedOrCreate(inner).inner
    override fun set(entity: Entity, value: T): Unit = run { entity.setAttached(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(entity: Entity): T? = entity.getAttached(inner)?.inner
    override fun sync(entity: Entity) {
        PlatformAttachmentsImpl.needsSyncing.add(entity)
    }
}