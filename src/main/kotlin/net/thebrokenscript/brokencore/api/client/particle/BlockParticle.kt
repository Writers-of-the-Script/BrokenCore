package net.thebrokenscript.brokencore.api.client.particle

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.renderer.LightTexture
import net.minecraft.core.BlockPos
import net.minecraft.util.FastColor
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.client.dsl.renderBlockState
import net.thebrokenscript.brokencore.api.dsl.BlockPos
import net.thebrokenscript.brokencore.api.dsl.MC
import org.joml.Matrix4f
import org.joml.Quaternionf



open class BlockParticle(
    level: ClientLevel,
    x: Double,
    y: Double,
    z: Double,
    private val state: BlockState
) : Particle(level, x, y, z) {
    val quaternion: Quaternionf = Quaternionf().identity()
    override fun render(
        buffer: VertexConsumer,
        camera: Camera,
        partialTicks: Float
    ) {
        val p = Vec3(x, y, z).subtract(camera.position).toVector3f()
        val po = Vec3(xo, yo, zo).subtract(camera.position).toVector3f()
        val pos = p.lerp(po, partialTicks)
        val blockLight =  level.getBrightness(
            LightLayer.BLOCK,
            BlockPos(pos).offset(camera.blockPosition)
        )
        val skyLight =  level.getBrightness(
            LightLayer.SKY,
            BlockPos(pos).offset(camera.blockPosition)
        )
        val matrix = Matrix4f().identity()
        matrix.translate(-0.5f,-0.5f,-0.5f)
        matrix.rotate(quaternion)
        matrix.translate(pos)


        MC.blockRenderer.renderBlockState(
            buffer,
            state,
            matrix,
            FastColor.ARGB32.colorFromFloat(alpha, rCol, gCol, bCol),
            LightTexture.pack(blockLight, skyLight)
        )
    }

    override fun getRenderType(): ParticleRenderType =
        ParticleRenderType.TERRAIN_SHEET
}