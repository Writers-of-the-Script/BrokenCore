package net.thebrokenscript.brokencore.api.util.data

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.thebrokenscript.brokencore.api.dsl.rowMajorOrder
import net.thebrokenscript.brokencore.api.util.CuboidBlockIterator
import java.util.function.BiConsumer

class CuboidArray<T> : Map<Vec3i, T> {
    val x: Int
    val y: Int
    val z: Int
    val sizeX: Int
    val sizeY: Int
    val sizeZ: Int
    override val size: Int
    private val iter get() = CuboidBlockIterator(
        x, y, z,
        x + sizeX, y + sizeY, z + sizeZ
    )
    private val data: Array<T?>
    private val cachedKeys: HashSet<Vec3i>

    private val xyMul: Int

    override val keys get() = HashSet(cachedKeys)
    override val values get() = data.filterNotNull()
    override val entries get() = buildSet { cachedKeys.forEach { add(PairEntry(it, tryGet(it))) } }

    override fun isEmpty() = cachedKeys.isEmpty()

    override fun containsKey(key: Vec3i) = data[key.x - this.x + ((key.y - this.y) * sizeX) + ((key.z - this.z) * xyMul)] != null

    override fun containsValue(value: T) = data.contains(value)

    constructor(x: Int, y: Int, z: Int, sizeX: Int, sizeY: Int, sizeZ: Int) {
        this.x = x
        this.y = y
        this.z = z
        this.sizeX = sizeX
        this.sizeY = sizeY
        this.sizeZ = sizeZ
        size = sizeX * sizeY * sizeZ
        xyMul = sizeX * sizeY
        @Suppress("UNCHECKED_CAST")
        data = arrayOfNulls<Any>(size) as Array<T?>
        cachedKeys = HashSet(size)
    }

    constructor(box: BoundingBox) : this(
        box.minX(),
        box.minY(),
        box.minZ(),
        box.xSpan,
        box.ySpan,
        box.zSpan
    )

    constructor(pos: Vec3i, size: Vec3i) : this(
        pos.x, pos.y, pos.z,
        size.x, size.y, size.z
    )

    override fun forEach(action: BiConsumer<in Vec3i, in T>) = iter.forEach { action.accept(it, tryGet(it))}
    override operator fun get(key: Vec3i) = data[key.x - this.x + ((key.y - this.y) * sizeX) + ((key.z - this.z) * xyMul)]
    operator fun get(x: Int, y: Int, z: Int) =
        data[x - this.x + ((y - this.y) * sizeX) + ((z - this.z) * xyMul)]


    override fun getOrDefault(key: Vec3i, defaultValue: T): T {
        return data[key.x - this.x + ((key.y - this.y) * sizeX) + ((key.z - this.z) * xyMul)] ?: defaultValue
    }

    operator fun set(pos: Vec3i, v: T) : T? {
        val i = pos.x - this.x + ((pos.y - this.y) * sizeX) + ((pos.z - this.z) * xyMul)
        val last = data[i]
        if (last == null) cachedKeys.add(pos)
        data[i] = v
        return last
    }

    operator fun set(x: Int, y: Int, z: Int, v: T) : T? {
        val i = x - this.x + ((y - this.y) * sizeX) + ((z - this.z) * xyMul)
        val last = data[i]
        if (last == null) cachedKeys.add(Vec3i(x, y, z))
        data[i] = v
        return last
    }

    fun remove(pos: Vec3i): T? {
        val i = pos.x - this.x + ((pos.y - this.y) * sizeX) + ((pos.z - this.z) * xyMul)
        val last = data[i]
        data[i] = null
        cachedKeys.remove(pos)
        return last
    }

    fun putIfAbsent(pos: Vec3i, v: T) {
        val i = pos.x - this.x + ((pos.y - this.y) * sizeX) + ((pos.z - this.z) * xyMul)
        if (data[i] == null) {
            data[i] = v
            cachedKeys.add(pos)
        }
    }


    private fun tryGet(key: Vec3i) = get(key) ?: throw NullPointerException("this should never happen")

}
fun CuboidArray<BlockPos>.getOrInput(pos: Vec3i) = getOrDefault(pos, pos)
