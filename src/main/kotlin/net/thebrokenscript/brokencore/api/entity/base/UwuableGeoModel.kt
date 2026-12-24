package net.thebrokenscript.brokencore.api.entity.base

import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.model.GeoModel

@Suppress("OVERRIDE_DEPRECATION")
abstract class UwuableGeoModel<T> : GeoModel<T>() where T : Uwuable, T : GeoAnimatable {
    abstract val modelPath: ResourceLocation
    abstract val texturePath: ResourceLocation?
    abstract val animationPath: ResourceLocation?
    abstract val uwuModelPath: ResourceLocation?
    abstract val uwuTexturePath: ResourceLocation?

    override fun getModelResource(animatable: T) =
        if (animatable.isUwu && uwuModelPath != null) uwuModelPath else modelPath

    override fun getTextureResource(animatable: T) =
        if (animatable.isUwu && uwuTexturePath != null) uwuTexturePath else texturePath ?: MissingTextureAtlasSprite.getLocation()

    override fun getAnimationResource(animatable: T) =
        if (animationPath != null) animationPath else BCApi.id("animations/nothing.animation.json")
}
