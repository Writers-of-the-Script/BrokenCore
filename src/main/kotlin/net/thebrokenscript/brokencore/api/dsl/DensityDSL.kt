package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.Holder
import net.minecraft.world.level.levelgen.DensityFunction
import net.minecraft.world.level.levelgen.DensityFunctions
import net.minecraft.world.level.levelgen.synth.NormalNoise

operator fun DensityFunction.plus(o: DensityFunction): DensityFunction = DensityFunctions.add(this, o)
operator fun DensityFunction.plus(o: Double): DensityFunction = DensityFunctions.add(this, DensityFunctions.constant(o))
operator fun DensityFunction.times(o: DensityFunction): DensityFunction = DensityFunctions.mul(this, o)
operator fun DensityFunction.times(o: Double): DensityFunction = DensityFunctions.mul(this, DensityFunctions.constant(o))
operator fun Double.times(o: DensityFunction): DensityFunction = o * this
operator fun DensityFunction.unaryMinus(): DensityFunction = this * -1.0
operator fun DensityFunction.minus(o: DensityFunction): DensityFunction = this + (-o)
operator fun DensityFunction.minus(o: Double): DensityFunction = this + (-o)

fun max(a: DensityFunction, b: DensityFunction): DensityFunction = DensityFunctions.max(a, b)
fun const(v: Double): DensityFunction = DensityFunctions.constant(v)
fun noise(n: Holder<NormalNoise.NoiseParameters>, xz: Double, y: Double = xz): DensityFunction =
    DensityFunctions.noise(n, xz, y)
fun min(a: DensityFunction, b: DensityFunction): DensityFunction = DensityFunctions.min(a, b)