package net.thebrokenscript.brokencore.impl.config

import net.thebrokenscript.brokencore.api.config.Config
import net.thebrokenscript.brokencore.api.platform.PlatformUtil

class ChatConfig : Config.SubGroup() {
    var enableChatResponses by b(true, "Enable the chat responses system.")
    var forceFastResponses by b(!PlatformUtil.isProduction(), "Force all chat responses to react instantly.")

    // TODO enabledChatResponses "A list of chat responses that can be enabled or disabled."
}
