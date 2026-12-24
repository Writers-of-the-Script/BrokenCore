package net.thebrokenscript.brokencore.impl.mixin.features.gravity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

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
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements EntityGravityExt {
    @Unique private boolean bc$hasLandTravel;
    @Unique private double bc$landVertical;
    @Unique private float bc$landDrag;

    @Shadow public float yBodyRot;
    @Shadow public float attackAnim;

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Unique
    private Vec3 bc$animationMotion() {
        return bc$toVanilla(new Vec3(getX() - xo, getY() - yo, getZ() - zo));
    }

    @Unique
    private boolean bc$hasTiltedAnimationFrame() {
        var frame = bc$getFrame();
        return Math.abs(frame.x()) > 1.0E-8 || Math.abs(frame.z()) > 1.0E-8;
    }

    @WrapOperation(
        method = "calculateEntityAnimation",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;updateWalkAnimation(F)V"
        )
    )
    private void bc$walkInGravityFrame(
        LivingEntity entity, float distance, Operation<Void> original, @Local(argsOnly = true) boolean includeVertical
    ) {
        if (bc$hasTiltedAnimationFrame()) {
            var motion = bc$animationMotion();
            distance = (float) (includeVertical ? motion.length() : motion.horizontalDistance());
        }

        original.call(entity, distance);
    }

    @ModifyArgs(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;tickHeadTurn(FF)F"
        )
    )
    private void bc$bodyHeadingInGravityFrame(Args args) {
        if (!bc$hasTiltedAnimationFrame() || isPassenger()) return;

        var motion = bc$animationMotion();

        boolean moving = motion.horizontalDistanceSqr() > 0.0025;

        args.set(1, moving ? (float) motion.horizontalDistance() * 3.0F : 0.0F);

        if (attackAnim > 0.0F) return;

        float heading = yBodyRot;

        if (moving) {
            heading = (float) Math.toDegrees(Mth.atan2(motion.z, motion.x)) - 90.0F;
            if (Math.abs(Mth.wrapDegrees(getYRot() - heading)) > 95.0F) heading -= 180.0F;
        }
        args.set(0, heading);
    }

    @WrapMethod(method = "travel")
    private void bc$trackLandTravel(Vec3 input, Operation<Void> original) {
        boolean previous = bc$hasLandTravel;
        double previousVertical = bc$landVertical;
        float previousDrag = bc$landDrag;

        bc$hasLandTravel = false;

        try {
            original.call(input);
        } finally {
            bc$hasLandTravel = previous;
            bc$landVertical = previousVertical;
            bc$landDrag = previousDrag;
        }
    }

    @WrapOperation(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getGravity()D"
        )
    )
    public double bc$scaleTravelGravity(LivingEntity instance, Operation<Double> original) {
        return original.call(instance) * bc$getGravityScale();
    }

    @WrapOperation(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;",
            ordinal = 0
        )
    )
    public Vec3 bc$readFallSpeedAlongGravity(LivingEntity instance, Operation<Vec3> original) {
        return bc$toVanilla(original.call(instance));
    }

    @WrapOperation(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;handleRelativeFrictionAndCalculateMovement(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"
        )
    )
    public Vec3 bc$enterVanillaFrame(LivingEntity instance, Vec3 input, float friction, Operation<Vec3> original) {
        float drag = instance.onGround() ? friction * 0.91F : 0.91F;
        Vec3 local = bc$toVanilla(original.call(instance, input, friction));

        bc$hasLandTravel = true;
        bc$landVertical = local.y;
        bc$landDrag = drag;

        return local;
    }

    @WrapOperation(
        method = "travel",
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;getBlockPosBelowThatAffectsMyMovement()Lnet/minecraft/core/BlockPos;"
            )
        ),
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(DDD)V"
        )
    )
    public void bc$leaveVanillaFrame(LivingEntity instance, double x, double y, double z, Operation<Void> original) {
        var world = bc$toWorld(new Vec3(x, y, z));
        Vec3 support = bc$getGravityGroundNormal();
        if (bc$hasLandTravel && support != null && !instance.shouldDiscardFriction()) {
            Vec3 up = bc$toWorld(new Vec3(0, 1, 0));

            double gravityDelta = y - bc$landVertical * 0.98F;

            if (support.dot(up) < 0.99999 && gravityDelta <= 1.0E-8) {

                world = bc$toWorld(new Vec3(x, bc$landVertical * bc$landDrag, z))
                    .add(support.scale(Math.min(0, gravityDelta)));
            }
        }
        original.call(instance, world.x, world.y, world.z);
    }

    @WrapOperation(
        method = "aiStep",
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;lerpHeadRotationStep(ID)V"
            )
        ),
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;"
        )
    )
    public Vec3 bc$readAiVelocityVanillaFrame(LivingEntity instance, Operation<Vec3> original) {
        return bc$toVanilla(original.call(instance));
    }

    @WrapOperation(
        method = "aiStep",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(DDD)V"
        )
    )
    public void bc$writeAiVelocityWorldFrame(
        LivingEntity instance,
        double x,
        double y,
        double z,
        Operation<Void> original
    ) {
        var world = bc$toWorld(new Vec3(x, y, z));

        original.call(instance, world.x, world.y, world.z);
    }

    @WrapOperation(
        method = "jumpFromGround",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;"
        )
    )
    public Vec3 bc$readJumpVelocityAlongGravity(LivingEntity instance, Operation<Vec3> original) {
        return bc$toVanilla(original.call(instance));
    }

    @WrapOperation(
        method = "jumpFromGround",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(DDD)V"
        )
    )
    public void bc$writeJumpVelocity(LivingEntity instance, double x, double y, double z, Operation<Void> original) {
        var world = bc$toWorld(new Vec3(x, y, z));

        original.call(instance, world.x, world.y, world.z);
    }

    @WrapOperation(
        method = "jumpFromGround",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"
        )
    )
    public void bc$rotateSprintJumpBoost(LivingEntity instance, Vec3 boost, Operation<Void> original) {
        original.call(instance, bc$toWorld(boost));
    }
}
