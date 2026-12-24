package net.thebrokenscript.brokencore.api.client.level

import net.minecraft.client.renderer.DimensionSpecialEffects
import net.minecraft.world.phys.Vec3

open class SimpleDimensionFX(
    cloudLevel: Float,
    hasGround: Boolean,
    skyType: SkyType,
    forceBrightLightmap: Boolean,
    constantAmbientLight: Boolean,
    private val overrideFogColor: Vec3? = null,
    private val isFoggyOverride: Boolean = true
) : DimensionSpecialEffects(cloudLevel, hasGround, skyType, forceBrightLightmap, constantAmbientLight) {
    override fun getBrightnessDependentFogColor(color: Vec3, sunHeight: Float): Vec3 = overrideFogColor?.multiply(
        sunHeight.toDouble(),
        sunHeight.toDouble(),
        sunHeight.toDouble()
    ) ?: color.multiply(
        (sunHeight * 0.94f + 0.06f).toDouble(),
        (sunHeight * 0.94f + 0.06f).toDouble(),
        (sunHeight * 0.91f + 0.09f).toDouble()
    )
    override fun isFoggyAt(x: Int, y: Int) = isFoggyOverride
}
