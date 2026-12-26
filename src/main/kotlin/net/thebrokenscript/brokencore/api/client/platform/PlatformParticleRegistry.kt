package net.thebrokenscript.brokencore.api.client.platform

import net.minecraft.client.particle.ParticleEngine
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import java.util.ServiceLoader

abstract class PlatformParticleRegistry {
    protected val entries = mutableListOf<Pair<SimpleParticleType, ParticleEngine.SpriteParticleRegistration<SimpleParticleType>>>()


    fun register(particleType: SimpleParticleType, provider: ParticleEngine.SpriteParticleRegistration<SimpleParticleType>) {
        entries.add(particleType to provider)
    }

    @ForceRuntimeInit
    companion object : PlatformParticleRegistry() {
        val INSTANCE: PlatformParticleRegistry = ServiceLoader.load(PlatformParticleRegistry::class.java).first()
    }
}