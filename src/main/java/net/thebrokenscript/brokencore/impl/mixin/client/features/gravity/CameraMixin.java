package net.thebrokenscript.brokencore.impl.mixin.client.features.gravity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.gravity.GravityEye;
import net.thebrokenscript.brokencore.impl.gravity.GravitySettings;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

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
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private Entity entity;

    @Unique private final Quaterniond bc$display = new Quaterniond();
    @Unique private final Quaternionf bc$frame = new Quaternionf();
    @Unique private final Vector3d bc$scratch = new Vector3d();
    @Unique private Entity bc$trackedEntity;
    @Unique private long bc$lastNanos;

    @Unique
    private void bc$stepDisplayFrame(EntityGravityExt gravity) {
        var target = gravity.bc$getFrame();
        var now = System.nanoTime();

        if (entity != bc$trackedEntity) {
            bc$trackedEntity = entity;
            bc$display.set(target);
            bc$lastNanos = now;

            return;
        }

        var dt = (now - bc$lastNanos) * 1.0E-9;

        bc$lastNanos = now;
        bc$display.slerp(target, 1.0 - Math.exp(-GravitySettings.getOrientationRate() * dt));
    }

    @SuppressWarnings("UnresolvedMixinReference")
    @WrapOperation(
        method = { "setRotation(FFF)V", "setRotation(FF)V" },
        at = @At(
            value = "INVOKE",
            target = "Lorg/joml/Quaternionf;rotationYXZ(FFF)Lorg/joml/Quaternionf;"
        )
    )
    public Quaternionf bc$gravityRotation(
        Quaternionf instance,
        float angleY,
        float angleX,
        float angleZ,
        Operation<Quaternionf> original
    ) {
        var rotation = original.call(instance, angleY, angleX, angleZ);

        if (!(entity instanceof EntityGravityExt gravity)) {
            return rotation;
        }

        bc$stepDisplayFrame(gravity);
        bc$display.get(bc$frame);

        return rotation.premul(bc$frame);
    }

    @WrapOperation(
        method = "setup",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"
        )
    )
    private void bc$eyeAlongGravity(
        Camera instance,
        double x,
        double y,
        double z,
        Operation<Void> original,
        @Local(argsOnly = true) float partialTick
    ) {
        if (!(entity instanceof EntityGravityExt)) {
            original.call(instance, x, y, z);
            return;
        }

        var eyeHeight = y - Mth.lerp(partialTick, entity.yo, entity.getY());

        bc$display.transform(0.0, 1.0, 0.0, bc$scratch);

        var up = new Vec3(bc$scratch.x, bc$scratch.y, bc$scratch.z);
        var eye = GravityEye.eyePosition(entity.getBoundingBox(), up, eyeHeight);
        var anchor = eye.subtract(entity.position());

        original.call(instance, x + anchor.x, y - eyeHeight + anchor.y, z + anchor.z);
    }
}