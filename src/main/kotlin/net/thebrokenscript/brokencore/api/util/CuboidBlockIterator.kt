package net.thebrokenscript.brokencore.api.util

import net.minecraft.core.BlockPos
import net.minecraft.world.level.levelgen.structure.BoundingBox

class CuboidBlockIterator(
    private val startX: Int,
    private val startY: Int,
    private val startZ: Int,
    endX: Int,
    endY: Int,
    endZ: Int
): Iterator<BlockPos> {

    constructor(minPos: BlockPos, maxPos: BlockPos) : this(
        minPos.x, minPos.y, minPos.z,
        maxPos.x, maxPos.y, maxPos.z,
    )
    constructor(box: BoundingBox) : this(
        box.minX(), box.minY(), box.minZ(),
        box.maxX(), box.maxY(), box.maxZ(),
    )
    val startPos = BlockPos(startX, startY, startZ)
    val sizeX: Int = endX - startX
    val sizeY: Int = endY - startY
    val sizeZ: Int = endZ - startZ
    val totalSize: Int = this.sizeX * this.sizeY * this.sizeZ
    var blocksIterated = 0; private set
    var x = 0; private set
    var y = 0; private set
    var z = 0; private set
    val finished; get() = blocksIterated == totalSize

    override fun next(): BlockPos {
        if (hasNext()) {
            this.x = this.blocksIterated % this.sizeX
            val i = this.blocksIterated / this.sizeX
            this.y = i % this.sizeY
            this.z = i / this.sizeY
            ++this.blocksIterated
        }
        return BlockPos(startX + x, startY + y, startZ + z)
    }

    override fun hasNext() = this.blocksIterated != this.totalSize
}