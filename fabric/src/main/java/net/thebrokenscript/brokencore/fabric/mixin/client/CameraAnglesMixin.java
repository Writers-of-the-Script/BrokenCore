package net.thebrokenscript.brokencore.fabric.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.thebrokenscript.brokencore.api.platform.CameraAngles;
import net.thebrokenscript.brokencore.fabric.FabricCameraAngles;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraAnglesMixin {
    @Shadow private float xRot;
    @Shadow
    private float yRot;
    @Shadow @Final
    private Quaternionf rotation;
    @Shadow @Final private Vector3f forwards;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;
    @Shadow @Final private static Vector3f FORWARDS;
    @Shadow @Final private static Vector3f UP;
    @Shadow @Final private static Vector3f LEFT;

    @Inject(method = "setup", at = @At("TAIL"))
    private void tbs$computeAngles(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse,
                                   float partialTick, CallbackInfo ci) {
        CameraAngles angles = new CameraAngles(this.yRot, this.xRot, 0f, partialTick);
        if (!FabricCameraAngles.fire(angles)) return;
        if (angles.getYaw() == this.yRot && angles.getPitch() == this.xRot && angles.getRoll() == 0f) return;

        this.yRot = angles.getYaw();
        this.xRot = angles.getPitch();
        float rad = (float) (Math.PI / 180.0);
        this.rotation.rotationYXZ((float) Math.PI - this.yRot * rad, -this.xRot * rad, -angles.getRoll() * rad);
        FORWARDS.rotate(this.rotation, this.forwards);
        UP.rotate(this.rotation, this.up);
        LEFT.rotate(this.rotation, this.left);
    }
}
