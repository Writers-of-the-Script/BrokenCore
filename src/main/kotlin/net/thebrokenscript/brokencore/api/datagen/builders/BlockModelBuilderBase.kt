package net.thebrokenscript.brokencore.api.datagen.builders

import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.datagen.util.ModelBuilderBase

abstract class BlockModelBuilderBase(protected val block: Block, files: ExistingFileHelper) : ModelBuilderBase(files)
