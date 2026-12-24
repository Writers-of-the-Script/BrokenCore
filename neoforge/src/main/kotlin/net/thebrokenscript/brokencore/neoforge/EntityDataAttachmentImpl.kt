package net.thebrokenscript.brokencore.neoforge

import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.attachment.AttachmentType
import net.thebrokenscript.brokencore.api.data.EntityDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

class EntityDataAttachmentImpl<T : NbtSerializable>(private val inner: () -> AttachmentType<NbtSerializableWrapper<T>>) :
    EntityDataAttachment<T> {
    override fun get(entity: Entity): T = entity.getData(inner).inner
    override fun set(entity: Entity, value: T): Unit = run { entity.setData(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(entity: Entity): T? = entity.getExistingData(inner()).orElse(null)?.inner
    override fun sync(entity: Entity) = entity.syncData(inner)
}