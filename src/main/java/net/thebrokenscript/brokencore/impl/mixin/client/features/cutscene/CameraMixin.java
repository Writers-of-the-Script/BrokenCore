package net.thebrokenscript.brokencore.impl.mixin.client.features.cutscene;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.client.cutscene.CameraOverrides;
import net.thebrokenscript.brokencore.api.mixinterfaces.CameraExt;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin implements CameraExt {
    @Shadow @Final private static Vector3f FORWARDS;
    @Shadow @Final private static Vector3f UP;
    @Shadow @Final private static Vector3f LEFT;

    @Unique private CameraOverrides bc$overrides = new CameraOverrides();

    @Unique private Vec3 bc$position = new Vec3(0, 0, 0);
    @Unique private final BlockPos.MutableBlockPos bc$blockPosition = new BlockPos.MutableBlockPos();
    @Unique private final Quaternionf bc$rotation = new Quaternionf();

    @Unique private final Vector3f bc$forwards = new Vector3f(FORWARDS);
    @Unique private final Vector3f bc$up = new Vector3f(UP);
    @Unique private final Vector3f bc$left = new Vector3f(LEFT);

    @Override
    public @NotNull CameraOverrides getBc$overrides() {
        return bc$overrides;
    }

    @Override
    public void setBc$overrides(@NotNull CameraOverrides cameraOverrides) {
        bc$overrides = cameraOverrides;
    }

    @Override
    public void bc$updateOverrides() {
        float yRot = bc$overrides.getTransform().getRotation().getYaw();
        float xRot = bc$overrides.getTransform().getRotation().getPitch();

        bc$rotation.rotationYXZ(Mth.PI - yRot * Mth.DEG_TO_RAD, -xRot * Mth.DEG_TO_RAD, 0F);

        FORWARDS.rotate(bc$rotation, bc$forwards);
        UP.rotate(bc$rotation, bc$up);
        LEFT.rotate(bc$rotation, bc$left);

        bc$position = new Vec3(bc$overrides.getTransform().getPosition());
        bc$blockPosition.set(bc$position.x, bc$position.y, bc$position.z);
    }

    @Inject(
        method = "getPosition",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overridePosition(CallbackInfoReturnable<Vec3> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$position);
    }

    @Inject(
        method = "getBlockPosition",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideBlockPosition(CallbackInfoReturnable<BlockPos> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$blockPosition);
    }

    @Inject(
        method = "getXRot",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideXRot(CallbackInfoReturnable<Float> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$overrides.getTransform().getRotation().getPitch());
    }

    @Inject(
        method = "getYRot",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideYRot(CallbackInfoReturnable<Float> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$overrides.getTransform().getRotation().getYaw());
    }

    @Inject(
        method = "rotation",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideRotation(CallbackInfoReturnable<Quaternionf> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$rotation);
    }

    @WrapOperation(
        method = "getNearPlane",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Camera;forwards:Lorg/joml/Vector3f;"
        )
    )
    public Vector3f bc$fixNearPlaneForwards(Camera instance, Operation<Vector3f> original) {
        return bc$overrides.getActive() ? bc$forwards : original.call(instance);
    }

    @WrapOperation(
        method = "getNearPlane",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Camera;left:Lorg/joml/Vector3f;"
        )
    )
    public Vector3f bc$fixNearPlaneLeft(Camera instance, Operation<Vector3f> original) {
        return bc$overrides.getActive() ? bc$left : original.call(instance);
    }

    @WrapOperation(
        method = "getNearPlane",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Camera;up:Lorg/joml/Vector3f;"
        )
    )
    public Vector3f bc$fixNearPlaneUp(Camera instance, Operation<Vector3f> original) {
        return bc$overrides.getActive() ? bc$up : original.call(instance);
    }

    @WrapOperation(
        method = "getFluidInCamera",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Camera;position:Lnet/minecraft/world/phys/Vec3;"
        )
    )
    public Vec3 bc$fixFluidCheckPos(Camera instance, Operation<Vec3> original) {
        return bc$overrides.getActive() ? bc$position : original.call(instance);
    }

    @WrapOperation(
        method = "getFluidInCamera",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Camera;blockPosition:Lnet/minecraft/core/BlockPos$MutableBlockPos;"
        )
    )
    public BlockPos.MutableBlockPos bc$fixFluidCheckBlockPos(
        Camera instance,
        Operation<BlockPos.MutableBlockPos> original
    ) {
        return bc$overrides.getActive() ? bc$blockPosition : original.call(instance);
    }

    @Inject(
        method = "getLookVector",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideLookVector(CallbackInfoReturnable<Vector3f> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$forwards);
    }

    @Inject(
        method = "getUpVector",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideUpVector(CallbackInfoReturnable<Vector3f> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$up);
    }

    @Inject(
        method = "getLeftVector",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideLeftVector(CallbackInfoReturnable<Vector3f> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(bc$left);
    }

    @Inject(
        method = "isDetached",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$overrideDetached(CallbackInfoReturnable<Boolean> cir) {
        if (bc$overrides.getActive()) cir.setReturnValue(true);
    }

    // Prevent changing it while overrides are active

    @Inject(
        method = "move",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$preventMove(float zoom, float dy, float dx, CallbackInfo ci) {
        if (bc$overrides.getActive()) ci.cancel();
    }

    @Inject(
        method = "setRotation",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$preventRotate(float yRot, float xRot, CallbackInfo ci) {
        if (bc$overrides.getActive()) ci.cancel();
    }

    @Inject(
        method = "setPosition(Lnet/minecraft/world/phys/Vec3;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$preventChangePos(Vec3 pos, CallbackInfo ci) {
        if (bc$overrides.getActive()) ci.cancel();
    }
}
