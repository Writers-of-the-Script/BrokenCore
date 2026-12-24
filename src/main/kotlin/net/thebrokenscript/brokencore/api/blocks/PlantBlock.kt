package net.thebrokenscript.brokencore.api.blocks

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

open class PlantBlock(properties: Properties, private val shape: VoxelShape = Shapes.block()) : BushBlock(properties) {
    override fun codec(): MapCodec<PlantBlock> = simpleCodec { PlantBlock(it, shape) }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        val ofs = state.getOffset(level, pos)
        return shape.move(ofs.x, ofs.y, ofs.z)
    }
}