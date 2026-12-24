package net.thebrokenscript.brokencore.api.util

// random math bs GO!!

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.util.KeyDispatchDataCodec
import net.minecraft.world.level.levelgen.DensityFunction
import kotlin.math.floor
import kotlin.math.sqrt

class VoronoiWebFunction(
    val seedNoise: DensityFunction.NoiseHolder,
    val cellSize: Double,
    val verticalStretch: Double,
    val warpX: DensityFunction,
    val warpY: DensityFunction,
    val warpZ: DensityFunction,
    val warpStrength: Double,
    val thickness: DensityFunction,
    val keepChance: Double,
) : DensityFunction {

    private val seed: Long = seedNoise.getValue(1234.567, 89.01, 2345.678).toRawBits()

    override fun compute(ctx: DensityFunction.FunctionContext): Double {
        val x = (ctx.blockX() + warpX.compute(ctx) * warpStrength) / cellSize
        val y = (ctx.blockY() + warpY.compute(ctx) * warpStrength) / (cellSize * verticalStretch)
        val z = (ctx.blockZ() + warpZ.compute(ctx) * warpStrength) / cellSize

        val cx = floor(x).toInt()
        val cy = floor(y).toInt()
        val cz = floor(z).toInt()

        var d1 = Double.MAX_VALUE
        var h1 = 0L

        var d2 = Double.MAX_VALUE
        var h2 = 0L

        var d3 = Double.MAX_VALUE
        var h3 = 0L

        var d4 = Double.MAX_VALUE
        var h4 = 0L

        for (ox in -1..1) for (oy in -1..1) for (oz in -1..1) {
            val ix = cx + ox
            val iy = cy + oy
            val iz = cz + oz
            val h = hash(ix, iy, iz)

            val dx = ix + jitter(h, 0) - x
            val dy = iy + jitter(h, 21) - y
            val dz = iz + jitter(h, 42) - z
            val d = dx * dx + dy * dy + dz * dz

            if (d < d1) {
                d4 = d3
                h4 = h3

                d3 = d2
                h3 = h2

                d2 = d1
                h2 = h1

                d1 = d
                h1 = h
            } else if (d < d2) {
                d4 = d3
                h4 = h3

                d3 = d2
                h3 = h2

                d2 = d
                h2 = h
            } else if (d < d3) {
                d4 = d3
                h4 = h3

                d3 = d
                h3 = h
            } else if (d < d4) {
                d4 = d
                h4 = h
            }
        }

        val r1 = sqrt(d1)
        val r3 = sqrt(d3)
        val r4 = sqrt(d4)

        val metric = when {
            kept(h1, h2, h3) -> r3 - r1
            kept(h1, h2, h4) || kept(h1, h3, h4) || kept(h2, h3, h4) -> r4 - r1
            else -> r4 - r1 + 1.0
        }

        return thickness.compute(ctx) - metric * cellSize
    }

    private fun kept(a: Long, b: Long, c: Long): Boolean {
        if (keepChance >= 1.0) return true

        val roll = (mix(a + b + c) ushr 11).toDouble() / (1L shl 53)
        return roll < keepChance
    }

    private fun hash(x: Int, y: Int, z: Int) =
        mix(seed + x * 341873128712L + y * 132897987541L + z * 42317861L)

    private fun mix(v: Long): Long {
        var h = v
        h = (h xor (h ushr 33)) * -0xae502812aa7333L
        h = (h xor (h ushr 33)) * -0x3b314601e57a13adL
        return h xor (h ushr 33)
    }

    private fun jitter(h: Long, shift: Int) = 0.15 + 0.7 * ((h ushr shift) and 0x1FFFFF).toDouble() / 0x1FFFFF

    override fun fillArray(array: DoubleArray, provider: DensityFunction.ContextProvider) =
        provider.fillAllDirectly(array, this)

    override fun mapAll(visitor: DensityFunction.Visitor): DensityFunction = visitor.apply(
        VoronoiWebFunction(
            visitor.visitNoise(seedNoise), cellSize, verticalStretch,
            warpX.mapAll(visitor), warpY.mapAll(visitor), warpZ.mapAll(visitor),
            warpStrength, thickness.mapAll(visitor), keepChance
        )
    )

    override fun minValue() = minOf(thickness.minValue(), 0.0) - cellSize * 4.5
    override fun maxValue() = thickness.maxValue()
    override fun codec(): KeyDispatchDataCodec<out DensityFunction> = CODEC

    companion object {
        @JvmField
        val MAP_CODEC: MapCodec<VoronoiWebFunction> = RecordCodecBuilder.mapCodec { i ->
            i.group(
                DensityFunction.NoiseHolder.CODEC.fieldOf("seed_noise").forGetter { it.seedNoise },
                Codec.DOUBLE.fieldOf("cell_size").forGetter { it.cellSize },
                Codec.DOUBLE.fieldOf("vertical_stretch").forGetter { it.verticalStretch },
                DensityFunction.HOLDER_HELPER_CODEC.fieldOf("warp_x").forGetter { it.warpX },
                DensityFunction.HOLDER_HELPER_CODEC.fieldOf("warp_y").forGetter { it.warpY },
                DensityFunction.HOLDER_HELPER_CODEC.fieldOf("warp_z").forGetter { it.warpZ },
                Codec.DOUBLE.fieldOf("warp_strength").forGetter { it.warpStrength },
                DensityFunction.HOLDER_HELPER_CODEC.fieldOf("thickness").forGetter { it.thickness },
                Codec.DOUBLE.optionalFieldOf("keep_chance", 1.0).forGetter { it.keepChance },
            ).apply(i, ::VoronoiWebFunction)
        }

        @JvmField
        val CODEC: KeyDispatchDataCodec<VoronoiWebFunction> = KeyDispatchDataCodec.of(MAP_CODEC)
    }
}