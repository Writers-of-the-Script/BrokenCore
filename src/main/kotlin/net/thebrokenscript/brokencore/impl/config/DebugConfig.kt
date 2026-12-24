package net.thebrokenscript.brokencore.impl.config

import net.thebrokenscript.brokencore.api.config.Config
import net.thebrokenscript.brokencore.api.platform.PlatformUtil

class DebugConfig : Config.SubGroup() {
    var registryDebugLogging by b(!PlatformUtil.isProduction(), "Enable BrokenReg's debug logging.")
}
