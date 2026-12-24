package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCSounds {
    val VINE_BOOM = BCReg.sound("vine_boom") {
        simple()
        subtitle = "Fuck You"
    }
}
