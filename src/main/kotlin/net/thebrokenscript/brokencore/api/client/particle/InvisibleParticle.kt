package net.thebrokenscript.brokencore.api.client.particle

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleRenderType

class InvisibleParticle(
    level: ClientLevel, x: Double, y: Double, z: Double,
    vx: Double = 0.0, vy: Double = 0.0, vz: Double = 0.0,
    lifetime: Int = 0
): Particle(
    level, x, y, z, vx, vy, vz
) {
    init {
        this.lifetime = lifetime
    }

    override fun render(
        buffer: VertexConsumer,
        camera: Camera,
        partialTicks: Float
    ) {}

    override fun getRenderType(): ParticleRenderType = ParticleRenderType.NO_RENDER

}