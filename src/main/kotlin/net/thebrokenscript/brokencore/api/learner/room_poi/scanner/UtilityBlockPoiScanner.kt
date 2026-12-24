package net.thebrokenscript.brokencore.api.learner.room_poi.scanner

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.AbstractFurnaceBlock
import net.minecraft.world.level.block.AnvilBlock
import net.minecraft.world.level.block.BlastFurnaceBlock
import net.minecraft.world.level.block.BrewingStandBlock
import net.minecraft.world.level.block.CartographyTableBlock
import net.minecraft.world.level.block.CauldronBlock
import net.minecraft.world.level.block.CraftingTableBlock
import net.minecraft.world.level.block.EnchantingTableBlock
import net.minecraft.world.level.block.FurnaceBlock
import net.minecraft.world.level.block.GrindstoneBlock
import net.minecraft.world.level.block.LoomBlock
import net.minecraft.world.level.block.SmithingTableBlock
import net.minecraft.world.level.block.SmokerBlock
import net.minecraft.world.level.block.StonecutterBlock
import net.minecraft.world.level.block.TorchBlock
import net.minecraft.world.level.block.WallTorchBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.Shapes
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object UtilityBlockPoiScanner : RoomPoiScanner() {
    internal val utilityBlocks = mapOf(
        FurnaceBlock::class.java to "furnace",
        SmokerBlock::class.java to "smoker",
        BlastFurnaceBlock::class.java to "blast_furnace",
        CartographyTableBlock::class.java to "cartography_table",
        SmithingTableBlock::class.java to "smithing_table",
        EnchantingTableBlock::class.java to "enchanting_table",
        LoomBlock::class.java to "loom",
        GrindstoneBlock::class.java to "grindstone",
        CauldronBlock::class.java to "cauldron",
        StonecutterBlock::class.java to "stonecutter",
        BrewingStandBlock::class.java to "brewing_stand",
        AnvilBlock::class.java to "anvil",
        TorchBlock::class.java to "torch",
        WallTorchBlock::class.java to "torch",
        // do not move this before the smithing table because it extends the crafting table class
        CraftingTableBlock::class.java to "crafting_table",
    )
    internal val utilityBlockNames = utilityBlocks.values



    override fun trigger(
        blockPos: BlockPos,
        state: BlockState,
        level: Level
    ): Boolean {
        var passed = false
        utilityBlocks.forEach { (klass, _) ->
            if (klass.isInstance(state.block)) {
                passed = true
                return@forEach
            }
        }
        return passed
    }

    override fun scan(
        blockPos: BlockPos,
        state: BlockState,
        level: Level,
        skipPositions: HashSet<BlockPos>
    ) = RoomPoi(Shapes.create(AABB(blockPos)), blockPos, utilityBlocks[state.block::class.java] ?: "unknown")

}