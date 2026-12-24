package net.thebrokenscript.brokencore.api.entity.layer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.cache.`object`.BakedGeoModel
import software.bernie.geckolib.renderer.GeoRenderer
import software.bernie.geckolib.renderer.layer.GeoRenderLayer

class BasicTexturedLayer<T : GeoAnimatable>(
    private val texture: ResourceLocation, entityRendererIn: GeoRenderer<T>
) : GeoRenderLayer<T>(entityRendererIn) {
    override fun render(
        poseStack: PoseStack,
        animatable: T,
        bakedModel: BakedGeoModel,
        renderType: RenderType?,
        bufferSource: MultiBufferSource,
        buffer: VertexConsumer?,
        partialTick: Float,
        packedLight: Int,
        packedOverlay: Int
    ) {
        val glowRenderType = RenderType.eyes(texture)

        this.getRenderer().reRender(
            this.getDefaultBakedModel(animatable),
            poseStack,
            bufferSource,
            animatable,
            glowRenderType,
            bufferSource.getBuffer(glowRenderType),
            partialTick,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            0xFFFFFF
        )
    }

    companion object {
        fun <T : GeoAnimatable> create(id: ResourceLocation): (entityRendererIn: GeoRenderer<T>) -> BasicTexturedLayer<T> =
            {
                BasicTexturedLayer(id, it)
            }
    }
}
