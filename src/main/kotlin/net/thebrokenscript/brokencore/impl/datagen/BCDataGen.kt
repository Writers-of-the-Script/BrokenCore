package net.thebrokenscript.brokencore.impl.datagen

import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput

object BCDataGen {
    fun register(output: PackOutput, consumer: (DataProvider) -> Unit) {
        consumer(BCLangGen(output))
    }
}