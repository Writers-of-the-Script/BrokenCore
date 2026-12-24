package net.thebrokenscript.brokencore.api.registry.builders

import net.thebrokenscript.brokencore.api.event.RandomEvent
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

/**
 * A simple builder for a [RandomEvent].
 */
@RegistryDslMarker
class EventBuilder<T : RandomEvent>(parent: BrokenReg, name: String, ctor: () -> T) :
    SimpleLocalizedBuilder<EventBuilder<T>, RandomEvent, T>(
        parent, BCRegistries.EVENTS_KEY, name, ctor, Localizers.EVENT
    )
