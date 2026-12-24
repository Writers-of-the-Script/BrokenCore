package net.thebrokenscript.brokencore.api.commands

import com.mojang.brigadier.arguments.ArgumentType
import net.minecraft.commands.synchronization.ArgumentTypeInfo
import net.thebrokenscript.brokencore.impl.mixin.features.commands.ArgumentTypeInfosAccessor

object ArgumentTypeRegistration {
    @JvmStatic
    @Synchronized
    fun <A : ArgumentType<*>, T : ArgumentTypeInfo.Template<A>, I : ArgumentTypeInfo<A, T>> registerByClass(
        infoClass: Class<out ArgumentType<out Any>>,
        argumentTypeInfo: I
    ): I {
        ArgumentTypeInfosAccessor.`bc$getByClass`()[infoClass] = argumentTypeInfo
        return argumentTypeInfo
    }
}
