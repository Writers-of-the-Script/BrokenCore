package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.core.registries.Registries
import net.thebrokenscript.brokencore.api.commands.arguments.EnumArgument
import net.thebrokenscript.brokencore.api.commands.arguments.ResourceLocationSetArgument
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

// This has to be done in Java because of type casting rules in Kotlin.
@ForceRuntimeInit
object BCArgumentTypes {
    private val ENUM_COMMAND_ARGUMENT_TYPE = BCReg.generic(
        Registries.COMMAND_ARGUMENT_TYPE, "enum"
    ) {
        EnumArgument.register()
        //DoubleListArgument.Companion.register()
    }

    private val RESOURCE_LOCATION_ARGUMENT_TYPE = BCReg.generic(Registries.COMMAND_ARGUMENT_TYPE, "resource_location") {
        ResourceLocationSetArgument.register()
    }
}