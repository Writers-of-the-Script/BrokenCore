package net.thebrokenscript.brokencore.impl.mixin.features.multipart;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntity;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntityPart;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartSubEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(
        method = "renderHitbox",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLineBox(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/phys/AABB;FFFF)V"
        )
    )
    private static void bc$renderMultipartBoxes(
        PoseStack poseStack,
        VertexConsumer buffer,
        Entity p_entity,
        float red,
        float green,
        float blue,
        float alpha,
        CallbackInfo ci
    ) {
        if (p_entity instanceof MultipartEntity mpe) {
            double x = -Mth.lerp(red, p_entity.xOld, p_entity.getX());
            double y = -Mth.lerp(red, p_entity.yOld, p_entity.getY());
            double z = -Mth.lerp(red, p_entity.zOld, p_entity.getZ());

            for (MultipartEntityPart<?> part : mpe.getParts()) {
                poseStack.pushPose();

                double xOffs = x + Mth.lerp(red, part.xOld, part.getX());
                double yOffs = y + Mth.lerp(red, part.yOld, part.getY());
                double zOffs = z + Mth.lerp(red, part.zOld, part.getZ());

                poseStack.translate(xOffs, yOffs, zOffs);

                LevelRenderer.renderLineBox(
                    poseStack,
                    buffer,
                    part.getBoundingBox().move(-part.getX(), -part.getY(), -part.getZ()),
                    0.25F,
                    1.0F,
                    0.0F,
                    1.0F
                );

                poseStack.popPose();
            }
            for (MultipartSubEntity<?> part : mpe.getSubEntities()) {
                poseStack.pushPose();

                double xOffs = x + Mth.lerp(red, part.xOld, part.getX());
                double yOffs = y + Mth.lerp(red, part.yOld, part.getY());
                double zOffs = z + Mth.lerp(red, part.zOld, part.getZ());

                poseStack.translate(part.getX(), part.getY(), part.getZ());

                LevelRenderer.renderLineBox(
                    poseStack,
                    buffer,
                    part.getBoundingBox().move(-part.getX() + x, -part.getY() + y, -part.getZ() + z),
                    0.F,
                    0.0F,
                    1.0F,
                    1.0F
                );

                poseStack.popPose();
            }
        }
    }
}
