package net.thebrokenscript.brokencore.impl.config

import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.config.UI
import net.thebrokenscript.brokencore.api.config.Config
import net.thebrokenscript.brokencore.api.event.RandomEvent
import net.thebrokenscript.brokencore.api.platform.PlatformUtil

class EventsConfig : Config.SubGroup() {
    var enableRandomEvents by b(true, "Enable random events.")
    var rerollEvents by b(true, "Enable rerolling events until the engine finds one that can execute.")

    @UI(UI.Mode.EVENTS, label = "Enabled Events")
    var disabledEvents by list(
        { "" }, "Random event IDs to enable.", initial = emptyList(),
        validator = { it is String && ResourceLocation.tryParse(it) != null }
    )

    var eventDebug by b(
        !PlatformUtil.isProduction(), "Enable debugging of events. will tell player what event is attempted to run."
    )

    fun isEnabled(event: ResourceKey<RandomEvent>) = event.location().toString() !in disabledEvents
}