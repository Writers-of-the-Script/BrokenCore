package net.thebrokenscript.brokencore.api.client.renderer.block

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.render.geo.TexturedCube
import net.thebrokenscript.brokencore.api.structure_nodes.block.entity.StructureNodeBlockEntity

@UnfinishedApi
class StructureNodeRenderer : BlockEntityRenderer<StructureNodeBlockEntity> {


    override fun render(
        blockEntity: StructureNodeBlockEntity,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int
    ) {
        val cube = TexturedCube.oneTextureBlock().buffer(
            poseStack, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, 1f,1f,1f,1f
        )
        blockEntity.node.renderPreview(blockEntity, partialTick, poseStack, bufferSource, cube)
    }

    override fun shouldRenderOffScreen(blockEntity: StructureNodeBlockEntity) = blockEntity.renderingPreview
    override fun shouldRender(blockEntity: StructureNodeBlockEntity, cameraPos: Vec3) = blockEntity.renderingPreview

}