package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.particle.ParticleEngine
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.thebrokenscript.brokencore.api.client.platform.PlatformParticleRegistry

class PlatformParticleRegistryImpl : PlatformParticleRegistry() {

    @JvmSynthetic internal fun forEach(consumer: (SimpleParticleType, ParticleEngine.SpriteParticleRegistration<SimpleParticleType>) -> Unit) {
        entries.forEach { (val first, val second) ->
            consumer(first, second)
        }
    }

}