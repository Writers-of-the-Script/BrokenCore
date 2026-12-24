package net.thebrokenscript.brokencore.api.platform

import net.minecraft.nbt.CompoundTag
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
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import java.util.*

interface PlatformAttachments {
    fun <T : NbtSerializable> registerEntity(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>? = null, ctor: () -> T): EntityDataAttachment<T>
    fun <T : NbtSerializable> registerChunk(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>? = null, ctor: () -> T): ChunkDataAttachment<T>
    fun <T : NbtSerializable> registerLevel(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>? = null, ctor: () -> T): LevelDataAttachment<T>
    fun <T : NbtSerializable> registerBlockEntity(reg: BrokenReg, id: String, sync: ByteArrayConverter<T>? = null, ctor: () -> T): BlockEntityDataAttachment<T>
    fun getPersistentEntityData(entity: Entity): CompoundTag
    fun getPersistentChunkData(chunk: ChunkAccess): CompoundTag
    fun getPersistentBlockEntityData(blockEntity: BlockEntity): CompoundTag
    fun getPersistentLevelData(level: Level): CompoundTag

    companion object : PlatformAttachments by ServiceLoader.load(PlatformAttachments::class.java).first()
}