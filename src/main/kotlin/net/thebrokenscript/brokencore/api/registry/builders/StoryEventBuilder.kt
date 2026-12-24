package net.thebrokenscript.brokencore.api.registry.builders

import net.thebrokenscript.brokencore.api.event.StoryEvent
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

/**
 * A simple builder for a [StoryEvent].
 */
@RegistryDslMarker
class StoryEventBuilder<T : StoryEvent>(parent: BrokenReg, name: String, ctor: () -> T) :
    SimpleLocalizedBuilder<StoryEventBuilder<T>, StoryEvent, T>(
        parent, BCRegistries.STORY_EVENTS_KEY, name, ctor, Localizers.EVENT
    )
