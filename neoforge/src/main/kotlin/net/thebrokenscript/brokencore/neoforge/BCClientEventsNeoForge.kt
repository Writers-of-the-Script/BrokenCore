package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.particle.ParticleEngine
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent
import net.thebrokenscript.brokencore.api.client.platform.PlatformParticleRegistry

@EventBusSubscriber(Dist.CLIENT)
object BCClientEventsNeoForge {
    @JvmStatic
    @SubscribeEvent
    fun registerParticles(event: RegisterParticleProvidersEvent) {
        (PlatformParticleRegistry.INSTANCE as PlatformParticleRegistryImpl).forEach { type, provider ->
            event.registerSpriteSet(type, provider)
        }
    }
}