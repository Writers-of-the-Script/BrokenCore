package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;

import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.client.cinematic.ChaseCamera;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import net.thebrokenscript.brokencore.api.registry.handlers.ClientPlayerAnimationHandler;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    @Final
    private Quaternionf rotation;
    @Shadow @Final private Vector3f forwards;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    private Vec3 position;

    @Shadow
    protected abstract void move(float zoom, float dy, float dx);

    @Inject(method = "setup", at = @At("TAIL"))
    private void bc$cinematic(BlockGetter level, Entity entity, boolean detached,
                               boolean reverse, float partialTick, CallbackInfo ci) {
        CinematicCamera.frame(partialTick);
        ChaseCamera.frame();

        if (CinematicCamera.shouldRenderBody()) this.setPosition(position.x, position.y - 0.05, position.z);

        if (!Minecraft.getInstance().options.bobView().get()) return;

        float yaw   = CinematicCamera.yaw()   + ChaseCamera.yaw();
        float pitch = CinematicCamera.pitch() + ChaseCamera.pitch();
        float roll  = Math.clamp(CinematicCamera.roll() + ChaseCamera.roll(), -12f, 12f);
        if (yaw == 0f && pitch == 0f && roll == 0f) return;

        this.rotation.rotateY((float) Math.toRadians(-yaw));
        this.rotation.rotateX((float) Math.toRadians(-pitch));
        this.rotation.rotateZ((float) Math.toRadians(roll));

        this.forwards.set(0f, 0f, -1f).rotate(this.rotation);
        this.up.set(0f, 1f, 0f).rotate(this.rotation);
        this.left.set(-1f, 0f, 0f).rotate(this.rotation);
    }

    @Inject(method = "setup", at = @At("TAIL"))
    private void bc$animatic(BlockGetter level, Entity entity, boolean detached,
                              boolean reverse, float partialTick, CallbackInfo ci) {

        var minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        if (!minecraft.options.getCameraType().isFirstPerson()) return;

        var manager = PlayerAnimationAccess.getPlayerAnimManager(minecraft.player);

        if (!manager.isActive()) {
            ClientPlayerAnimationHandler.INSTANCE.setSyncCamera(false);
            ClientPlayerAnimationHandler.INSTANCE.setBodyVisible(false);
        }

        if (!manager.isActive()) return;

        if (!ClientPlayerAnimationHandler.INSTANCE.getSyncCamera()) return;

        var headBoneTrans = manager.get3DTransform(new PlayerAnimBone("head"));
        var bodyBoneTrans = manager.get3DTransform(new PlayerAnimBone("body"));

        float headBonePosZ = headBoneTrans.positionZ / 16;
        float headBonePosY = headBoneTrans.positionY / 16;
        float headBonePosX = headBoneTrans.positionX / 16;
        float headBoneRotX = headBoneTrans.rotX;
        float headBoneRotY = headBoneTrans.rotY;
        float headBoneRotZ = headBoneTrans.rotZ;

        float bodyBonePosZ = bodyBoneTrans.positionZ / 16;
        float bodyBonePosY = bodyBoneTrans.positionY / 16;
        float bodyBonePosX = bodyBoneTrans.positionX / 16;
        float bodyBoneRotX = bodyBoneTrans.rotX;
        float bodyBoneRotY = bodyBoneTrans.rotY;
        float bodyBoneRotZ = bodyBoneTrans.rotZ;

        float mergedBonePosZ = headBonePosZ + bodyBonePosZ;
        float mergedBonePosY = headBonePosY + bodyBonePosY;
        float mergedBonePosX = headBonePosX + bodyBonePosX;
        float mergedBoneRotX = headBoneRotX + bodyBoneRotX;
        float mergedBoneRotY = headBoneRotY + bodyBoneRotY;
        float mergedBoneRotZ = headBoneRotZ + bodyBoneRotZ;

        this.move(-mergedBonePosZ, mergedBonePosY, -mergedBonePosX);

        this.rotation.rotateX(-mergedBoneRotX);
        this.rotation.rotateY(-mergedBoneRotY);
        this.rotation.rotateZ(mergedBoneRotZ);
    }
}
