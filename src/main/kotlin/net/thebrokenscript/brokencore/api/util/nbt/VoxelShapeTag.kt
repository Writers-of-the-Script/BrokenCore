package net.thebrokenscript.brokencore.api.util.nbt

import net.minecraft.nbt.LongArrayTag
import net.minecraft.nbt.NbtException
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
class VoxelShapeTag(val shape: VoxelShape) : LongArrayTag(
    buildList {
        shape.forAllBoxes { d, d1, d2, d3, d4, d5 ->
            add(d.toRawBits())
            add(d1.toRawBits())
            add(d2.toRawBits())
            add(d3.toRawBits())
            add(d4.toRawBits())
            add(d5.toRawBits())
        }
    }
) {

    constructor(nbt: LongArray) : this(
        nbt.run {
            if (nbt.size < 6) throw NbtException("Voxel shape tags must contain at least 6 longs")
            var shape = Shapes.empty()
            for (i in 0..<(nbt.size / 6)) {
                val shapeA = Shapes.create(
                    Double.fromBits(nbt[i * 6]),
                    Double.fromBits(nbt[i * 6 + 1]),
                    Double.fromBits(nbt[i * 6 + 2]),
                    Double.fromBits(nbt[i * 6 + 3]),
                    Double.fromBits(nbt[i * 6 + 4]),
                    Double.fromBits(nbt[i * 6 + 5]),
                )
                shape = Shapes.joinUnoptimized(shapeA, shape, BooleanOp.OR)
            }
            shape
        }
    )
}