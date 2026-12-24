package net.thebrokenscript.brokencore.api.client.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelPart
import net.thebrokenscript.brokencore.api.entity.anim.AnimatedMonster
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

// TODO: probably deprecate this

@SideOnly(Side.CLIENT)
open class AnimatedEntityModel<E : AnimatedMonster<*>>(protected val root: ModelPart) : HierarchicalModel<E>() {
    override fun root(): ModelPart = root

    override fun setupAnim(
        entity: E, limbSwing: Float, limbSwingAmount: Float, ageInTicks: Float, netHeadYaw: Float, headPitch: Float
    ) {
        root.allParts.forEach(ModelPart::resetPose)

        for ((_, v) in entity.internalAnims) {
            animate(v.first, v.second, ageInTicks)
        }
    }

    override fun renderToBuffer(
        poseStack: PoseStack, vertexConsumer: VertexConsumer, packedLight: Int, packedOverlay: Int, color: Int
    ) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, color)
    }
}