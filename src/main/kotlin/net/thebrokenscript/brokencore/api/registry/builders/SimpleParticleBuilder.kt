package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.client.particle.ParticleEngine
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.thebrokenscript.brokencore.api.client.platform.PlatformParticleRegistry
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.entries.CustomSimpleParticleType
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry

// I hope i did this right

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

    private var provider: ParticleEngine.SpriteParticleRegistration<SimpleParticleType>? = null
    private var isTextured = false



    @Suppress("UNCHECKED_CAST")
    fun provider(provider: ParticleEngine.SpriteParticleRegistration<SimpleParticleType>) {
        this.provider = provider
        isTextured = true
    }

    override fun createObject() = CustomSimpleParticleType(overrideLimiter)

    override fun onRegistered(entry: RegistryEntry<ParticleType<*>, SimpleParticleType>) {
        val type = entry.value()
        if (type is SimpleParticleType && isTextured) {
            PlatformParticleRegistry.INSTANCE.register(type, provider!!)
        }
    }

    override fun createEntry(key: ResourceKey<ParticleType<*>>): RegistryEntry<ParticleType<*>, SimpleParticleType> =
        RegistryEntry(key)
}