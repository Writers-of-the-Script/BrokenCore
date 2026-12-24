package net.thebrokenscript.brokencore.api.client.particle.group

import com.google.common.collect.EvictingQueue
import com.google.common.collect.Maps
import com.google.common.collect.Queues
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.CrashReport
import net.minecraft.ReportedException
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.core.particles.ParticleOptions
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.platform.PlatformRendering
import net.thebrokenscript.brokencore.impl.mixin.client.features.particle.ParticleEngineAccessor
import java.util.*

abstract class TextureSheetGroupParticle(
    level: ClientLevel, x: Double, y: Double, z: Double, val maxSubParticles: Int,
) : TextureSheetParticle(level, x, y, z) {
    private val particlesToAdd: Queue<Particle> = Queues.newArrayDeque()
    private val subParticles: IdentityHashMap<ParticleRenderType, Queue<Particle>> = Maps.newIdentityHashMap()
    protected val subParticleCount get() = subParticles.size

    final override fun render(
        buffer: VertexConsumer,
        camera: Camera,
        partialTicks: Float
    ) {
        renderRoot(buffer, camera, partialTicks)
        renderSubParticles(camera, partialTicks)
    }
    open fun renderRoot(
        buffer: VertexConsumer,
        camera: Camera,
        partialTicks: Float
    ) {
        super.render(buffer, camera, partialTicks)
    }

    protected open fun subRender(
        particle: Particle,
        renderType: ParticleRenderType,
        buffer: VertexConsumer,
        camera: Camera,
        partialTicks: Float
    ) = particle.render(buffer, camera, partialTicks)

    protected open fun subTick(particle: Particle) = particle.tick()
    protected open fun rootTick() = super.tick()

    final override fun tick() {
        rootTick()
        tickSubParticles()
    }

    private fun tickSubParticles() {
        this.subParticles.forEach { (_, queue: Queue<Particle>) ->
            if (!subParticles.isEmpty()) {
                val iterator: MutableIterator<Particle> = queue.iterator()
                while (iterator.hasNext()) {
                    val particle = iterator.next()
                    this.subTick(particle)
                    if (!particle.isAlive) iterator.remove()
                }
            }
        }

        var particle: Particle? = null
        if (!this.particlesToAdd.isEmpty()) {
            while (
                (this.particlesToAdd.poll().also { particle = it }) != null) {
                particle?.let {
                    this.subParticles.computeIfAbsent(particle.renderType) {
                        EvictingQueue.create(maxSubParticles)
                    }.add(particle)
                }
            }
        }
    }

    protected fun <T: ParticleOptions> addRelative(
        particle: T,
        xOfs: Double = 0.0, yOfs: Double = 0.0, zOfs: Double = 0.0,
        vx: Double = 0.0, vy: Double = 0.0, vz: Double = 0.0
    ) {
        if (RenderSystem.isOnRenderThread()) throw IllegalAccessException("Cannot add sub particles on render thread.")
        add(makeParticle(particle, xo + xOfs, yo + yOfs, zo + zOfs, vx, vy, vz))
    }

    protected fun <T: ParticleOptions> addRelativeWithVel(
        particle: T,
        xOfs: Double = 0.0, yOfs: Double = 0.0, zOfs: Double = 0.0,
        vx: Double = 0.0, vy: Double = 0.0, vz: Double = 0.0
    ) {
        if (RenderSystem.isOnRenderThread()) throw IllegalAccessException("Cannot add sub particles on render thread.")
        add(makeParticle(particle, xo + xOfs, yo + yOfs, zo + zOfs, xd + vx, yd + vy, zd + vz))
    }
    protected fun forEachSubParticle(consumer: (particle: Particle, renderType: ParticleRenderType) -> Unit) = subParticles.forEach {
        it.value.forEach{v -> consumer(v, it.key)}
    }

    protected fun <T: ParticleOptions> add(particle: T, x: Double, y: Double, z: Double, vx: Double, vy: Double, vz: Double) {
        if (RenderSystem.isOnRenderThread()) throw IllegalAccessException("Cannot add sub particles on render thread.")
        add(makeParticle(particle, x, y, z, vx, vy, vz))
    }

    protected fun add(particle: Particle?) {
        particle?.let { particlesToAdd.offer(particle) }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T: ParticleOptions> makeParticle(particle: T, x: Double, y: Double, z: Double, vx: Double, vy: Double, vz: Double): Particle? {
        val provider = PlatformRendering.particleProvider(MC.particleEngine, particle.type) as? ParticleProvider<T>
        return provider?.createParticle(particle, level, x, y, z, vx, vy, vz)
    }
    private fun renderSubParticles(camera: Camera, partialTick: Float) = (MC.particleEngine as ParticleEngineAccessor).`bc$getRenderOrder`().forEach { type ->
        subParticles[type]?.let {
            type.begin(Tesselator.getInstance(), MC.textureManager)?.let { buffer ->
                for (particle in it) try {
                    subRender(particle, type, buffer, camera, partialTick)
                } catch (throwable: Throwable) {
                    val report = CrashReport.forThrowable(throwable, "Rendering Particle")
                    val category = report.addCategory("Particle being rendered")
                    category.setDetail("Particle") { particle.toString() }
                    category.setDetail("Particle Type") { type.toString() }
                    throw ReportedException(report)
                }
                buffer.build()?.let(BufferUploader::drawWithShader)
            }
        }
    }
}