package net.thebrokenscript.brokencore.api.datagen

import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.util.reflect.findConstructor
import kotlin.reflect.KClass

inline fun <reified T : BaseDataGenerator> KClass<T>.factory() =
    T::class.findConstructor(PackOutput::class)?.let { ctor -> DataProvider.Factory<T> { ctor.call(it) as T } }

inline fun <reified T : BaseDataGenerator> KClass<T>.factory(reg: BrokenReg) =
    T::class.findConstructor(PackOutput::class, BrokenReg::class)
        ?.let { ctor -> DataProvider.Factory<T> { ctor.call(it, reg) as T } }
