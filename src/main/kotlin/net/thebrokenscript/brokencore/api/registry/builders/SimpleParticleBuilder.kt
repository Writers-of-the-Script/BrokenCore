package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.entries.CustomSimpleParticleType
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry

/**
 * A builder for a [SimpleParticleType].
 */
@RegistryDslMarker
class SimpleParticleBuilder(parent: BrokenReg, name: String) :
    AbstractBuilder<SimpleParticleBuilder, ParticleType<*>, SimpleParticleType, RegistryEntry<ParticleType<*>, SimpleParticleType>>(
        parent, Registries.PARTICLE_TYPE, name
    ) {
    /**
     * Override... the limiter?
     * Honestly I have no idea what this does, it just exists because vanilla requires it.
     */
    @JvmField
    var overrideLimiter = false

    override fun createObject() = CustomSimpleParticleType(overrideLimiter)

    override fun createEntry(key: ResourceKey<ParticleType<*>>): RegistryEntry<ParticleType<*>, SimpleParticleType> =
        RegistryEntry(key)
}