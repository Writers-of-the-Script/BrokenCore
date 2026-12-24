package net.thebrokenscript.brokencore.api.registry.datagen

import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.datagen.BaseDataGenerator
import net.thebrokenscript.brokencore.api.registry.BrokenReg

/**
 * A data generator with a parent [BrokenReg] instance.
 */
abstract class RegGenerator(output: PackOutput, protected val parent: BrokenReg) : BaseDataGenerator(output)
