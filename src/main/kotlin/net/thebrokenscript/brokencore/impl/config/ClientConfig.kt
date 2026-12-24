package net.thebrokenscript.brokencore.impl.config

import net.neoforged.fml.config.ModConfig
import net.thebrokenscript.brokencore.api.config.Config
import net.thebrokenscript.brokencore.api.platform.PlatformUtil

class ClientConfig : Config.Base(ModConfig.Type.CLIENT) {
    var disableCrashes by b(
        !PlatformUtil.isProduction(), "Disable the ability for mods to crash your game intentionally."
    )

    var runningSwitches by b(false, "Make switches run. Don't ask.")
}
