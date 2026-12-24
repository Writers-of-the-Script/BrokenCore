package net.thebrokenscript.brokencore.impl.config

import net.neoforged.fml.config.ModConfig
import net.thebrokenscript.brokencore.api.config.Config

class StartupConfig : Config.Base(ModConfig.Type.STARTUP)  {
    val debug by nested<DebugConfig>("Debugging configuration.")
}