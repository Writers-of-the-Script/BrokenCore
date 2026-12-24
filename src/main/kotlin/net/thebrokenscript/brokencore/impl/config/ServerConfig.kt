package net.thebrokenscript.brokencore.impl.config

import net.neoforged.fml.config.ModConfig
import net.thebrokenscript.brokencore.api.config.Config
import net.thebrokenscript.brokencore.api.platform.PlatformUtil

class ServerConfig : Config.Base(ModConfig.Type.COMMON)  {
    val events by nested<EventsConfig>("Events configuration.")
    val chat by nested<ChatConfig>("Chat responses configuration.")

    var enableCheats by b(!PlatformUtil.isProduction(), "Enable cheats.")
    var disableChunkRemoval by b(false, "Disable the ability for mods to delete entire chunks.")
}
