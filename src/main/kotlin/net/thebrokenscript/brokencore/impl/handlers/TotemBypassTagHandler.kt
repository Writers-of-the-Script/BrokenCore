package net.thebrokenscript.brokencore.impl.handlers

import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.LivingEntityEvents
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.registry.BCDamageTypeTags

@Suppress("unused")
@ForceRuntimeInit
object TotemBypassTagHandler {
    init {
        LivingEntityEvents.USE_TOTEM.on {
            if (source.`is`(BCDamageTypeTags.BYPASSES_TOTEM)) canceled = true
        }
    }
}
