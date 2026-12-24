@file:JvmName("BlockUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.tags.TagKey
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.Heightmap
import net.thebrokenscript.brokencore.api.data.BlockEntityDataAttachment
import net.thebrokenscript.brokencore.api.data.LevelDataAttachment

fun Block.default(): BlockState = defaultBlockState()

infix fun BlockState.matches(other: Block) = `is`(other)

fun BlockEntity.setDirty() {
    setChanged()
    level?.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL)
}

@Suppress("NOTHING_TO_INLINE")
inline infix fun BlockState.of(tag: TagKey<Block>) = `is`(tag)

infix fun BlockState.of(tag: Collection<TagKey<Block>>): Boolean {
    for (key in tag) if (`is`(key)) return true
    return false
}

infix fun BlockState.ofAny(blocks: Collection<Block>): Boolean {
    for (block in blocks) if (`is`(block)) return true
    return false
}

fun BlockState.ofAny(vararg blocks: Block): Boolean {
    for (block in blocks) if (`is`(block)) return true
    return false
}

fun <T> BlockEntity.getData(attachment: BlockEntityDataAttachment<T>) = attachment.get(this)
fun <T> BlockEntity.getDataOrNull(attachment: BlockEntityDataAttachment<T>) = attachment.getOrNull(this)
fun <T> BlockEntity.setData(attachment: BlockEntityDataAttachment<T>, v: T & Any) = attachment.set(this, v)
fun <T> BlockEntity.sync(attachment: BlockEntityDataAttachment<T>) = attachment.sync(this)
