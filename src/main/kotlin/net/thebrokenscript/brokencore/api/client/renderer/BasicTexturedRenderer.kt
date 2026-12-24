package net.thebrokenscript.brokencore.api.client.renderer

import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelLayers
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Mob

class BasicTexturedRenderer<T : Mob> private constructor(
    context: EntityRendererProvider.Context, private val location: ResourceLocation, offset: Float = 0.5f
) : HumanoidMobRenderer<T, HumanoidModel<T>>(context, HumanoidModel(context.bakeLayer(ModelLayers.PLAYER)), offset) {
    init {
        this.addLayer(
            HumanoidArmorLayer(
                this,
                HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.modelManager
            )
        )
    }

    override fun getTextureLocation(entity: T) = location

    companion object {
        fun <T : Mob> textured(
            location: ResourceLocation, offset: Float = 0.5f
        ): (EntityRendererProvider.Context) -> EntityRenderer<T> {
            return { cx -> BasicTexturedRenderer(cx, location, offset) }
        }
    }
}