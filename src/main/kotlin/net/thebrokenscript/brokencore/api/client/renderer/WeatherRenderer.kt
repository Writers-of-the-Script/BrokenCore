package net.thebrokenscript.brokencore.api.client.renderer

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import net.minecraft.client.Minecraft
import net.minecraft.client.ParticleStatus
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.FluidTags
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CampfireBlock
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

@SideOnly(Side.CLIENT)
@ForceRuntimeInit
class WeatherRenderer {
    private var soundTime: Int = 0


    fun render(
        texture: ResourceLocation,
        cameraPos: Vec3,
        scroll: Float,
        r: Float = 1f,
        g: Float = 1f,
        b: Float = 1f,
        a: Float = 1f,
        range: Int = 5,
        invertHeightCheck: Boolean = false,
        heightProvider: (level: ClientLevel, x: Int, z: Int) -> Int,
    ) {
        val level = MC.level ?: return
        val camX = cameraPos.x
        val camY = cameraPos.y
        val camZ = cameraPos.z
        val lightTexture = MC.gameRenderer.lightTexture()
        lightTexture.turnOnLightLayer()
        val blockX = Mth.floor(camX)
        val blockY = Mth.floor(camY)
        val blockZ = Mth.floor(camZ)
        val tess = Tesselator.getInstance()
        RenderSystem.disableCull()
        RenderSystem.enableBlend()
        RenderSystem.enableDepthTest()
        val range = max(1, min(range, 10))
        val rangeF = range.toFloat()
        RenderSystem.depthMask(Minecraft.useShaderTransparency())
        RenderSystem.setShader { GameRenderer.getParticleShader() }
        val blockPos = BlockPos.MutableBlockPos()

        for (z in blockZ - range..blockZ + range) {
            for (x in blockX - range..blockX + range) {
                val index = (z - blockZ + 16) * 32 + x - blockX + 16
                val sX = rainSizeX[index].toDouble() * 0.5
                val sZ = rainSizeZ[index].toDouble() * 0.5
                val heightY = heightProvider(level, x, z)
                var minY = blockY - range
                var maxY = blockY + range
                if (if (invertHeightCheck) minY > heightY else minY < heightY) minY = heightY
                if (if (invertHeightCheck) maxY > heightY else maxY < heightY) maxY = heightY
                var y = heightY
                if (if (invertHeightCheck) heightY > blockY else heightY < blockY) y = blockY
                if (minY != maxY) {
                    val seed = x * x * 3121 + x * 45238971 xor z * z * 418711 + z * 13761
                    val rand = RandomSource.create(seed.toLong())
                    RenderSystem.setShaderTexture(0, texture)
                    val buff = tess.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE)
                    val scroll = ((seed and 0xff).toFloat() + scroll) * (3f + rand.nextFloat())
                    val middleX = x.toDouble() + 0.5 - camX
                    val middleZ = z.toDouble() + 0.5 - camZ
                    val dist = sqrt(middleX * middleX + middleZ * middleZ).toFloat() / rangeF
                    val alpha = max(0f, ((1.0f - dist * dist) * 0.5f + 0.5f) * a)
                    blockPos.set(x, y, z)
                    val light = LevelRenderer.getLightColor(level, blockPos)
                    val minX = (x.toDouble() - camX - sX + 0.5).toFloat()
                    val maxX = (x.toDouble() - camX + sX + 0.5).toFloat()
                    val minZ = (z.toDouble() - camZ - sZ + 0.5).toFloat()
                    val maxZ = (z.toDouble() - camZ + sZ + 0.5).toFloat()
                    val miY = (minY.toDouble() - camY).toFloat()
                    val mxY = (maxY.toDouble() - camY).toFloat()
                    val minV = minY.toFloat() * 0.25f + scroll
                    val maxV = maxY.toFloat() * 0.25f + scroll
                    buff.addVertex(minX, mxY, minZ)
                        .setUv(0.0f, minV)
                        .setColor(r, g, b, alpha)
                        .setLight(light)
                    buff.addVertex(maxX, mxY, maxZ)
                        .setUv(1.0f, minV)
                        .setColor(r, g, b, alpha)
                        .setLight(light)
                    buff.addVertex(maxX, miY, maxZ)
                        .setUv(1.0f, maxV)
                        .setColor(r, g, b, alpha)
                        .setLight(light)
                    buff.addVertex(minX, miY, minZ)
                        .setUv(0.0f, maxV)
                        .setColor(r, g, b, alpha)
                        .setLight(light)
                    BufferUploader.drawWithShader(buff.buildOrThrow())
                }
            }
        }
        RenderSystem.enableCull()
        RenderSystem.disableBlend()
        lightTexture.turnOffLightLayer()
    }


    fun spawnParticles(
        center: Vec3,
        count: Int,
        particle: ParticleOptions,
        hotBlockParticle: ParticleOptions = particle,
        verticalRange: Int = 10,
        respectMinimalParticles: Boolean = true,
        extraOffset: Float = 0.0f,
        heightProvider: (level: ClientLevel, x: Int, z: Int) -> Int,
    ) {
        val level = MC.level ?: return
        if (respectMinimalParticles && MC.options.particles().get() == ParticleStatus.MINIMAL) return

        val randomSource = RandomSource.create(level.gameTime * 312987231L)
        val blockPos = BlockPos.containing(center)

        repeat(count) {
            val ofsX = randomSource.nextInt(21) - 10
            val ofsZ = randomSource.nextInt(21) - 10
            val y = heightProvider(level, blockPos.x + ofsX, blockPos.z + ofsZ)
            if (y > level.minBuildHeight && y <= blockPos.y + verticalRange && y >= blockPos.y - verticalRange) {
                val belowPos = BlockPos(blockPos.x, y - 1, blockPos.z)

                val localOfsX = randomSource.nextDouble()
                val localOfsZ = randomSource.nextDouble()
                val blockState = level.getBlockState(belowPos)
                val fluidState = level.getFluidState(belowPos)
                val voxelShape = blockState.getCollisionShape(level, belowPos)

                val m = max(voxelShape.max(
                    Direction.Axis.Y, localOfsX, localOfsZ),
                    fluidState.getHeight(level, belowPos).toDouble()
                )
                val particleOptions: ParticleOptions = if (
                    !fluidState.`is`(FluidTags.LAVA) && !blockState.`is`(Blocks.MAGMA_BLOCK) &&
                    !CampfireBlock.isLitCampfire(blockState)
                ) particle else hotBlockParticle
                level.addParticle(
                    particleOptions,
                    belowPos.x + localOfsX + ofsX,
                    belowPos.y + m + extraOffset,
                    belowPos.z + localOfsZ + ofsZ,
                    0.0,
                    0.0,
                    0.0
                )
            }
        }
    }
    fun playSounds(
        center: Vec3,
        sound: SoundEvent,
        muffledSound: SoundEvent,
        volume: Float = 0.2f,
        muffledVolume: Float = 0.1f,
        pitch: Float = 1f,
        muffledPitch: Float = 0.5f,
        delay: IntRange = 0..3,
        soundRange: Float = 8f,
        muffledSoundRange: Float = 8f,
        source: SoundSource = SoundSource.WEATHER,
        invertHeightCheck: Boolean = false,
        heightProvider: (level: ClientLevel, x: Int, z: Int) -> Int,
    ) {
        val level = MC.level ?: return
        val pos = BlockPos.containing(center)
        if (delay.random() < this.soundTime++) {
            this.soundTime = 0
            val height = heightProvider(level, pos.x, pos.z)
            val hPos = BlockPos(pos.x, height, pos.z)
            val b = if (invertHeightCheck)
                hPos.y < pos.y && height < Mth.floor(pos.y.toFloat())
                else hPos.y > pos.y && height > Mth.floor(pos.y.toFloat())
            if (b) {
                level.playLocalSound(
                    hPos,
                    muffledSound,
                    source,
                    muffledVolume * max(0f, 1f - (max(0, hPos.y - pos.y) / muffledSoundRange)),
                    muffledPitch,
                    false
                )
            } else {
                level.playLocalSound(
                    hPos,
                    sound,
                    source,
                    volume * max(0f, 1f - (max(0, hPos.y - pos.y) / soundRange)),
                    pitch,
                    false
                )
            }
        }
    }

    private val rainSizeX = FloatArray(1024)
    private val rainSizeZ = FloatArray(1024)
    init {
        for (x in 0..31) {
            for (z in 0..31) {
                val zCenter = (z - 16).toFloat()
                val xCenter = (x - 16).toFloat()
                val dist = Mth.sqrt(zCenter * zCenter + xCenter * xCenter)
                this.rainSizeX[x shl 5 or z] = -xCenter / dist
                this.rainSizeZ[x shl 5 or z] = zCenter / dist
            }
        }
    }
}