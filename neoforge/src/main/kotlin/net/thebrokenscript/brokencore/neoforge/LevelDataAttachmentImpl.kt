package net.thebrokenscript.brokencore.neoforge

import net.minecraft.world.level.Level
import net.neoforged.neoforge.attachment.AttachmentType
import net.thebrokenscript.brokencore.api.data.LevelDataAttachment
import net.thebrokenscript.brokencore.api.data.NbtSerializable

class LevelDataAttachmentImpl<T : NbtSerializable>(private val inner: () -> AttachmentType<NbtSerializableWrapper<T>>) :
    LevelDataAttachment<T> {
    override fun get(level: Level): T = level.getData(inner).inner
    override fun set(level: Level, value: T): Unit = run { level.setData(inner, NbtSerializableWrapper(value)) }
    override fun getOrNull(level: Level): T? = level.getExistingData(inner()).orElse(null)?.inner
    override fun sync(level: Level) = level.syncData(inner)
}