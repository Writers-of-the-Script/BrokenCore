package net.thebrokenscript.brokencore.impl.config

import net.thebrokenscript.brokencore.api.config.ConfigContainer
import net.thebrokenscript.brokencore.impl.registry.BCReg

object BCConfigs : ConfigContainer(BCReg) {
    val client = register<ClientConfig>()
    val server = register<ServerConfig>()
    val startup = register<StartupConfig>()
}

fun test() {

}