package net.thebrokenscript.brokencore.api.registry.builders.interfaces

import net.minecraft.resources.ResourceLocation

/**
 * A generator for language keys.
 */
fun interface Localizer {
    /**
     * Uses the [id] to build a [Pair] of (language key, localized (en_us) name).
     */
    fun localize(id: ResourceLocation): Pair<String, String>
}
