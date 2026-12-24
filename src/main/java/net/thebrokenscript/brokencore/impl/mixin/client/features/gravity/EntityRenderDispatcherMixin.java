package net.thebrokenscript.brokencore.impl.mixin.client.features.gravity;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.collision.OBB;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntity;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.AABBExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FULL TRANSPARENCY DISCLOSURE
 * <p>
 * This code was created with the ***assistance*** of LLM tools.
 * No code was directly written by an LLM, and LLMs were only used to help me understand the math
 * and theory behind all this stuff, since it's something I didn't know before.
 * I essentially used an LLM as a research aid.
 * (3blue1brown videos were also used to help :D)
 * <p>
 * I understand everything going on in this code, and I wrote it myself after using an LLM for research.
 * This isn't vibe-coded.
 * <p>
 * - Redstone
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Shadow
    private static void renderVector(PoseStack pose, VertexConsumer buffer, Vector3f origin, Vec3 vector, int color) {
        throw new AssertionError("Implemented via mixin");
    }

    // sigh

    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void bc$renderGravityEyeMarkers(
        PoseStack pose, VertexConsumer buffer, Entity entity, float partialTick,
        float red, float green, float blue, CallbackInfo ci
    ) {
        if (!(entity instanceof LivingEntity) || entity instanceof MultipartEntity) return;

        AABB bounds = entity.getBoundingBox();
        var ext = (AABBExt) bounds;

        if (!ext.bc$isGravityBody()) return;

        Vec3 center = bounds.getCenter().subtract(entity.position());

        bc$drawGravityBox(pose, buffer, ext.bc$obb(), center, red, green, blue, 1.0F, entity.getEyeHeight());

        Vec3 eye = entity.getEyePosition().subtract(entity.position());
        Vec3 look = entity.getViewVector(partialTick).normalize();

        renderVector(pose, buffer, new Vector3f((float) eye.x, (float) eye.y, (float) eye.z), look.scale(2.0), 0xFF0000FF);

        ci.cancel();
    }

    @WrapWithCondition(
        method = "renderHitbox",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLineBox(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/phys/AABB;FFFF)V",
            ordinal = 0
        )
    )
    private static boolean bc$renderGravityHitbox(
        PoseStack pose, VertexConsumer buffer, AABB bounds,
        float red, float green, float blue, float alpha
    ) {
        var ext = (AABBExt) bounds;
        if (!ext.bc$isGravityBody()) {
            return true;
        }

        bc$drawGravityBox(pose, buffer, ext.bc$obb(), bounds.getCenter(), red, green, blue, alpha, -1.0F);
        return false;
    }

    @Unique
    private static void bc$drawGravityBox(
        PoseStack pose, VertexConsumer buffer, OBB body, Vec3 center,
        float red, float green, float blue, float alpha, float eyeHeight
    ) {
        double x = (body.getMaxX() - body.getMinX()) * 0.5;
        double y = (body.getMaxY() - body.getMinY()) * 0.5;
        double z = (body.getMaxZ() - body.getMinZ()) * 0.5;
        pose.pushPose();
        try {
            pose.translate(center.x, center.y, center.z);
            pose.mulPose(new Quaternionf(body.getQuaternionF()));
            LevelRenderer.renderLineBox(pose, buffer, new AABB(-x, -y, -z, x, y, z), red, green, blue, alpha);
            if (eyeHeight >= 0.0F) {
                double eyeY = eyeHeight - y;
                LevelRenderer.renderLineBox(pose, buffer, new AABB(-x, eyeY - 0.01, -z, x, eyeY + 0.01, z),
                    1.0F, 0.0F, 0.0F, 1.0F);
            }
        } finally {
            pose.popPose();
        }
    }

    @WrapOperation(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getRenderOffset(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/world/phys/Vec3;"
        ),
        require = 0
    )
    private <E extends Entity> Vec3 bc$rotateRenderOffset(
        EntityRenderer<E> renderer, E entity, float partialTick, Operation<Vec3> original
    ) {
        Vec3 offset = original.call(renderer, entity, partialTick);
        if (offset.lengthSqr() == 0.0) return offset;

        var gravity = (EntityGravityExt) entity;
        gravity.bc$updateDisplayRotation();
        var rotation = gravity.bc$getDisplayRotation();
        if (bc$isIdentity(rotation.x(), rotation.y(), rotation.z())) return offset;
        var world = rotation.transform((float) offset.x, (float) offset.y, (float) offset.z, new Vector3f());
        return new Vec3(world.x(), world.y(), world.z());
    }

    @Unique
    private static boolean bc$isIdentity(float x, float y, float z) {
        return Math.abs(x) <= 1.0E-8F && Math.abs(y) <= 1.0E-8F && Math.abs(z) <= 1.0E-8F;
    }

    @WrapOperation(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
        )
    )
    public <E extends Entity> void bc$applyPoseOffsets(
        EntityRenderer<E> instance,
        E p_entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        Operation<Void> original
    ) {
        var gravity = (EntityGravityExt) p_entity;

        gravity.bc$updateDisplayRotation();

        var rotation = gravity.bc$getDisplayRotation();
        if (bc$isIdentity(rotation.x(), rotation.y(), rotation.z())) {
            original.call(instance, p_entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
            return;
        }

        var bounds = p_entity.getBoundingBox();
        var center = bounds.getCenter().subtract(p_entity.position());
        var nominalCenter = center.subtract(((AABBExt) bounds).bc$gravityBodyCenterOffset());

        poseStack.pushPose();
        try {
            poseStack.translate(center.x, center.y, center.z);
            poseStack.mulPose(new Quaternionf(rotation));
            poseStack.translate(-nominalCenter.x, -nominalCenter.y, -nominalCenter.z);
            original.call(instance, p_entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        } finally {
            poseStack.popPose();
        }
    }
}
