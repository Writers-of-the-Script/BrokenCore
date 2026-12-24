@file:JvmName("NbtUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderGetter
import net.minecraft.core.Vec3i
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntArrayTag
import net.minecraft.nbt.LongArrayTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.Tag
import net.minecraft.world.level.Level
import net.minecraft.world.level.WorldGenLevel
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.util.nbt.VoxelShapeTag

private typealias I = Int
private typealias D = Double

fun CompoundTag.incInt(key: String) = putInt(key, getInt(key) + 1).run { getInt(key) }
fun CompoundTag.decInt(key: String) = putInt(key, getInt(key) - 1).run { getInt(key) }

fun CompoundTag.addInt(key: String, add: Number) = putInt(key, getInt(key) + add.toInt()).run { getInt(key) }
fun CompoundTag.subInt(key: String, sub: Number) = putInt(key, getInt(key) - sub.toInt()).run { getInt(key) }

fun CompoundTag.incDouble(key: String) = putDouble(key, getDouble(key) + 1).run { getDouble(key) }
fun CompoundTag.decDouble(key: String) = putDouble(key, getDouble(key) - 1).run { getDouble(key) }

fun CompoundTag.addDouble(key: String, add: Number) =
    putDouble(key, getDouble(key) + add.toDouble()).run { getDouble(key) }

fun CompoundTag.subDouble(key: String, sub: Number) =
    putDouble(key, getDouble(key) - sub.toDouble()).run { getDouble(key) }

fun CompoundTag.getOptionalInt(key: String) = if (contains(key) && getTagType(key) == Tag.TAG_INT) {
    getInt(key)
} else {
    null
}

fun CompoundTag.getOptionalLong(key: String) = if (contains(key) && getTagType(key) == Tag.TAG_LONG) {
    getLong(key)
} else {
    null
}

// Booleans are just a byte.
fun CompoundTag.getOptionalBool(key: String) = if (contains(key) && getTagType(key) == Tag.TAG_BYTE) {
    getBoolean(key)
} else {
    null
}

fun CompoundTag.getOptional(key: String) = if (contains(key)) {
    get(key)
} else {
    null
}
fun LongArrayTag(vararg longs: Long) = LongArrayTag(longs)
fun IntArrayTag(vararg ints: Int) = IntArrayTag(ints)

fun CompoundTag.getVoxelShape(name: String) = VoxelShapeTag(getLongArray(name)).shape
fun CompoundTag.putVoxelShape(name: String, shape: VoxelShape) = put(name, VoxelShapeTag(shape))
fun CompoundTag.getBlockState(name: String, level: Level): BlockState = getBlockState(name, level.holderLookup(Registries.BLOCK))
fun CompoundTag.getBlockState(name: String, level: WorldGenLevel): BlockState = getBlockState(name, level.holderLookup(Registries.BLOCK))
fun CompoundTag.getBlockState(name: String, getter: HolderGetter<Block>): BlockState = NbtUtils.readBlockState(getter, getCompound(name))
fun CompoundTag.putBlockState(name: String, state: BlockState) = put(name, NbtUtils.writeBlockState(state))
fun CompoundTag.getBlockPos(name: String) = NbtUtils.readBlockPos(this, name).get()
fun CompoundTag.putBlockPos(name: String, pos: BlockPos) = put(name, NbtUtils.writeBlockPos(pos)) as IntArrayTag
fun CompoundTag.putVec3(name: String, v: Vec3) = put(name, LongArrayTag(v.x.raw(), v.y.raw(), v.z.raw())) as LongArrayTag
fun CompoundTag.putVec3i(name: String, v: Vec3i) = put(name, IntArrayTag(v.x, v.y, v.z)) as IntArrayTag
fun CompoundTag.putVec3(name: String, x: D, y: D, z: D) = putVec3(name, Vec3(x, y, z))
fun CompoundTag.putVec3i(name: String, x: I, y: I, z: I) = put(name, IntArrayTag(x, y, z)) as IntArrayTag
fun CompoundTag.getVec3(name: String) = getLongArray(name).let {
    if (it.size > 2) {
        Vec3(D.fromBits(it[0]), D.fromBits(it[1]), D.fromBits(it[2]))
    } else Vec3()
}
fun CompoundTag.getVec3i(name: String) = getIntArray(name).let { Vec3i(it[0], it[1], it[2]) }

