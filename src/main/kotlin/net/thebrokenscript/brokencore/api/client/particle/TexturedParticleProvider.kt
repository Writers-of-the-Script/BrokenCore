package net.thebrokenscript.brokencore.api.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.core.particles.SimpleParticleType

class TexturedParticleProvider<T : TextureSheetParticle>(
    private val spriteSet: SpriteSet,
    private val ctor: (ClientLevel, Double, Double, Double, Double, Double, Double, SpriteSet) -> T
) : ParticleProvider<SimpleParticleType> {
    override fun createParticle(
        typeIn: SimpleParticleType,
        level: ClientLevel,
        x: Double,
        y: Double,
        z: Double,
        xSpeed: Double,
        ySpeed: Double,
        zSpeed: Double
    ): Particle {
        return ctor(level, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet)
    }
}
