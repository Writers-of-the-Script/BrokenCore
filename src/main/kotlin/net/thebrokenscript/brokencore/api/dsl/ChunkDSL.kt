@file:JvmName("ChunkUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.level.chunk.ChunkAccess
import net.thebrokenscript.brokencore.api.data.ChunkDataAttachment

fun <T> ChunkAccess.getData(attachment: ChunkDataAttachment<T>) = attachment.get(this)
fun <T> ChunkAccess.getDataOrNull(attachment: ChunkDataAttachment<T>) = attachment.getOrNull(this)
fun <T> ChunkAccess.setData(attachment: ChunkDataAttachment<T>, v: T & Any) = attachment.set(this, v)
fun <T> ChunkAccess.sync(attachment: ChunkDataAttachment<T>) = attachment.sync(this)
