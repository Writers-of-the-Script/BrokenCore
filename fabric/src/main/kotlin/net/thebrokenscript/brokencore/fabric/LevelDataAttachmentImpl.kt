package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.attachment.v1.AttachmentType
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.data.LevelDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

@Suppress("UnstableApiUsage")
class LevelDataAttachmentImpl<T : NbtSerializable>(private val inner: AttachmentType<NbtSerializableWrapper<T>>) :
    LevelDataAttachment<T> {
    override fun get(level: Level): T = level.getAttachedOrCreate(inner).inner
    override fun set(level: Level, value: T): Unit = run { level.setAttached(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(level: Level): T? = level.getAttached(inner)?.inner
    override fun sync(level: Level) {
        PlatformAttachmentsImpl.needsSyncing.add(level)
    }
}