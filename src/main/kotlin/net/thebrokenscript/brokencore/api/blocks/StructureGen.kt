package net.thebrokenscript.brokencore.api.blocks

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.Block
import java.util.function.Supplier

/**
 * Utilities for structure generation blocks.
 *
 *
 */
@Deprecated("this is bad way to generate structures/dimensions, Make custom chunk generators!")
object StructureGen {
    /**
     * Recurses a generator block.
     *
     * @param pos The position to check.
     * @param ignoreTrigger The block that will cause it to not generate a structure.
     * @param generator The block that will spawn the structure and continue the generation process.
     */
    fun <I : Block, G : Block> ServerLevel.recurseGenerator(
        pos: BlockPos, ignoreTrigger: Supplier<I>, generator: Supplier<G>
    ) {
        if (!getBlockState(pos).`is`(ignoreTrigger.get())) {
            setBlock(pos, generator.get().defaultBlockState(), Block.UPDATE_ALL)
        }
    }
}