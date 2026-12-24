package net.thebrokenscript.brokencore.api.registry.entries

import net.minecraft.core.particles.SimpleParticleType

/**
 * A simple particle type that doesn't have a protected constructor.
 */
class CustomSimpleParticleType(overrideLimiter: Boolean) : SimpleParticleType(overrideLimiter)
