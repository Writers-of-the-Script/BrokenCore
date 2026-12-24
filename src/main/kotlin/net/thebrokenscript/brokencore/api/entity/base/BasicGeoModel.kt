package net.thebrokenscript.brokencore.api.entity.base

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.model.GeoModel

@Suppress("OVERRIDE_DEPRECATION")
abstract class BasicGeoModel<T : GeoAnimatable> : GeoModel<T>() {
    abstract val modelPath: ResourceLocation
    abstract val texturePath: ResourceLocation
    abstract val animationPath: ResourceLocation?

    override fun getModelResource(animatable: T) = modelPath
    override fun getTextureResource(animatable: T) = texturePath
    override fun getAnimationResource(animatable: T) = if (animationPath != null) animationPath else BCApi.id("animations/nothing.animation.json")
}
