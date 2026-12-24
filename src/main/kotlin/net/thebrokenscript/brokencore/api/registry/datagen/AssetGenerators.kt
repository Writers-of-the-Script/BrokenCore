package net.thebrokenscript.brokencore.api.registry.datagen

import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.registry.BrokenReg

open class AdvancementGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
open class BlockModelGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
open class BlockStateGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
open class ItemModelGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
open class JukeboxSongGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
open class DamageTypeGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
open class LootTableGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
open class RecipeGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)
