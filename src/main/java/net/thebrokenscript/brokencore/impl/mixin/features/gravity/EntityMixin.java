package net.thebrokenscript.brokencore.impl.mixin.features.gravity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.gravity.GravityCollision;
import net.thebrokenscript.brokencore.impl.gravity.GravityData;
import net.thebrokenscript.brokencore.impl.gravity.GravitySettings;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.AABBExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.joml.*;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.Math;
import java.util.List;
import java.util.Optional;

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
@Mixin(Entity.class)
public abstract class EntityMixin implements EntityGravityExt {
    @Unique private final Quaterniond bc$frame = new Quaterniond();
    @Unique private final Quaterniond bc$frameInverse = new Quaterniond();
    @Unique private final Quaternionf bc$displayRotation = new Quaternionf();
    @Unique private final Quaterniond bc$displayRotationIntermediary = new Quaterniond();
    @Unique private final Vector3d bc$displayOffset = new Vector3d();
    @Unique private long bc$lastDisplayUpdateNanos = -1;
    @Unique private double bc$gravityScale = 1.0;
    @Unique private Vector3fc bc$cachedDir;
    @Unique private boolean bc$tilted;
    @Unique private GravityCollision.Body bc$body;
    @Unique private GravityCollision.Move bc$movementResult;
    @Unique private Vec3 bc$groundNormal;
    @Unique private boolean bc$insideGravityMove;

    @Shadow @Final protected SynchedEntityData entityData;
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType") @Shadow public Optional<BlockPos> mainSupportingBlockPos;
    @Shadow public double xo;
    @Shadow public double yo;
    @Shadow public double zo;
    @Shadow private float eyeHeight;

    @Shadow
    public abstract Vec3 position();

    @Shadow private AABB bb;

    @Shadow
    public abstract boolean onGround();

    @Shadow
    public abstract int getId();

    @Shadow
    public abstract float getEyeHeight();

    @Shadow
    public abstract double getX();

    @Shadow
    public abstract double getY();

    @Shadow
    public abstract double getZ();

    @Inject(
        method = "<clinit>",
        at = @At("TAIL")
    )
    private static void bc$initGravityData(CallbackInfo ci) {
        GravityData.init();
    }

    @Unique
    private static Vec3 bc$rotate(Quaterniondc rotation, Vec3 vec) {
        var out = rotation.transform(vec.x, vec.y, vec.z, new Vector3d());

        return new Vec3(out.x, out.y, out.z);
    }

    @Unique
    private void bc$syncFrame() {
        var dir = bc$getCustomGravityDir();

        if (dir == bc$cachedDir) {
            return;
        }

        bc$cachedDir = dir;
        bc$body = null;
        bc$groundNormal = null;

        var length = dir.length();

        if (length < 1.0E-5f) {
            bc$gravityScale = 0.0;
            bc$frame.identity();
        } else {
            var upX = -dir.x() / length;
            var upY = -dir.y() / length;
            var upZ = -dir.z() / length;

            bc$gravityScale = length;

            if (upY < -0.999999f) {
                bc$frame.rotationX(Math.PI);
            } else {
                bc$frame.set(upZ, 0.0, -upX, 1.0 + upY).normalize();
            }
        }

        bc$frame.invert(bc$frameInverse);
        bc$tilted = Math.abs(bc$frame.x()) > 1.0E-8 || Math.abs(bc$frame.z()) > 1.0E-8;
    }

    @Unique
    private GravityCollision.Body bc$body() {
        bc$syncFrame();

        if (!bc$tilted) return null;

        var box = bb;

        if (bc$body == null || bc$body.source != box) {
            bc$body = GravityCollision.bodyFor((Entity) (Object) this, box, bc$frame);
        }

        return bc$body;
    }

    @ModifyReturnValue(method = "getBoundingBox", at = @At("RETURN"))
    private AABB bc$gravityBounds(AABB original) {
        if (entityData == null) return original;

        var body = bc$body();

        return body == null ? original : body.collisionBounds();
    }

    @ModifyVariable(method = "setBoundingBox", at = @At("HEAD"), argsOnly = true)
    private AABB bc$keepRawBounds(AABB bb) {
        var ext = (AABBExt) bb;
        if (!ext.bc$isGravityBody()) return bb;

        var body = ext.bc$obb();
        var offset = ext.bc$gravityBodyCenterOffset();

        return new AABB(body.getMinX(), body.getMinY(), body.getMinZ(),
            body.getMaxX(), body.getMaxY(), body.getMaxZ()).move(-offset.x, -offset.y, -offset.z);
    }

    @Override
    public Vec3 bc$getGravityGroundNormal() {
        bc$syncFrame();
        return bc$tilted && onGround() ? bc$groundNormal : null;
    }

    @Unique
    private Vec3 bc$eyePosition(GravityCollision.Body body, float partialTick) {
        var lerped = new Vec3(
            Mth.lerp(partialTick, xo, getX()),
            Mth.lerp(partialTick, yo, getY()),
            Mth.lerp(partialTick, zo, getZ())
        );

        var eye = body.feet.add(body.up.scale(getEyeHeight()));
        return lerped.add(eye.subtract(position()));
    }

    @WrapMethod(method = "getEyePosition()Lnet/minecraft/world/phys/Vec3;")
    private Vec3 bc$gravityEyePosition(Operation<Vec3> original) {
        var body = bc$body();
        return body == null ? original.call() : bc$eyePosition(body, 1.0F);
    }

    @WrapMethod(method = "getEyePosition(F)Lnet/minecraft/world/phys/Vec3;")
    private Vec3 bc$gravityEyePositionPartial(float partialTick, Operation<Vec3> original) {
        var body = bc$body();
        return body == null ? original.call(partialTick) : bc$eyePosition(body, partialTick);
    }

    @Override
    public Vector3fc bc$getCustomGravityDir() {
        return entityData.get(GravityData.DATA_CUSTOM_GRAVITY_DIR);
    }

    @Override
    public void bc$setCustomGravityDir(Vector3fc dir) {
        var value = dir.lengthSquared() > 1.0E-5f ? dir.normalize(new Vector3f()) : new Vector3f();

        entityData.set(GravityData.DATA_CUSTOM_GRAVITY_DIR, value);

        if (((Object) this) instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityDataPacket(
                getId(),
                List.of(SynchedEntityData.DataValue.create(GravityData.DATA_CUSTOM_GRAVITY_DIR, value))
            ));
        }
    }

    @Override
    public double bc$getGravityScale() {
        bc$syncFrame();

        return bc$gravityScale;
    }

    @Override
    public Quaterniondc bc$getFrame() {
        bc$syncFrame();

        return bc$frame;
    }

    @Override
    public Vec3 bc$toWorld(Vec3 vanillaVec) {
        bc$syncFrame();

        return bc$rotate(bc$frame, vanillaVec);
    }

    @Override
    public Vec3 bc$toVanilla(Vec3 worldVec) {
        bc$syncFrame();

        return bc$rotate(bc$frameInverse, worldVec);
    }

    @Override
    public boolean bc$isOnGroundGravityAware() {
        return onGround();
    }

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;defineSynchedData(Lnet/minecraft/network/syncher/SynchedEntityData$Builder;)V"
        )
    )
    public void bc$addCustomGravityData(Entity instance, SynchedEntityData.Builder builder, Operation<Void> original) {
        builder.define(GravityData.DATA_CUSTOM_GRAVITY_DIR, new Vector3f(0f, -1f, 0f));
        original.call(instance, builder);
    }

    @Unique private static final String SAVE_DATA_KEY = "brokencore$customGravityVector";

    @Inject(
        method = "load",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"
        )
    )
    public void bc$readGravitySaveData(CompoundTag compound, CallbackInfo ci) {
        if (compound.contains(SAVE_DATA_KEY, Tag.TAG_COMPOUND)) {
            var cur = compound.getCompound(SAVE_DATA_KEY);

            entityData.set(
                GravityData.DATA_CUSTOM_GRAVITY_DIR, new Vector3f(
                    cur.contains("x", Tag.TAG_FLOAT) ? cur.getFloat("x") : 0f,
                    cur.contains("y", Tag.TAG_FLOAT) ? cur.getFloat("y") : -1f,
                    cur.contains("z", Tag.TAG_FLOAT) ? cur.getFloat("z") : 0f
                )
            );
        }
    }

    @Inject(
        method = "saveWithoutId",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"
        )
    )
    public void bc$writeGravitySaveData(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
        var vec = new CompoundTag();
        var dir = bc$getCustomGravityDir();

        vec.putFloat("x", dir.x());
        vec.putFloat("y", dir.y());
        vec.putFloat("z", dir.z());

        compound.put(SAVE_DATA_KEY, vec);
    }

    @WrapOperation(
        method = "applyGravity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
        )
    )
    public Vec3 bc$rotateGravity(Vec3 instance, double x, double y, double z, Operation<Vec3> original) {
        var world = bc$toWorld(new Vec3(x, y, z)).scale(bc$getGravityScale());

        return original.call(instance, world.x, world.y, world.z);
    }

    @WrapOperation(
        method = "moveRelative",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getInputVector(Lnet/minecraft/world/phys/Vec3;FF)Lnet/minecraft/world/phys/Vec3;"
        )
    )
    public Vec3 bc$rotateInputVector(Vec3 relative, float amount, float yRot, Operation<Vec3> original) {
        return bc$toWorld(original.call(relative, amount, yRot));
    }

    @WrapMethod(method = "calculateViewVector")
    public Vec3 bc$rotateViewVector(float xRot, float yRot, Operation<Vec3> original) {
        return bc$toWorld(original.call(xRot, yRot));
    }

    @WrapMethod(method = "move")
    private void bc$gravityMove(MoverType type, Vec3 movement, Operation<Void> original) {
        var previous = bc$movementResult;
        boolean previousInside = bc$insideGravityMove;

        bc$movementResult = null;
        bc$insideGravityMove = true;

        try {
            original.call(type, movement);
        } finally {
            bc$movementResult = previous;
            bc$insideGravityMove = previousInside;
        }
    }

    @WrapOperation(
        method = "move",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;maybeBackOffFromEdge(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/MoverType;)Lnet/minecraft/world/phys/Vec3;"
        )
    )
    private Vec3 bc$gravitySneak(Entity instance, Vec3 movement, MoverType mover, Operation<Vec3> original) {
        var body = bc$body();
        if (body == null) return original.call(instance, movement, mover);
        if (!(instance instanceof Player player) || !instance.onGround() || !player.isShiftKeyDown()
            || player.getAbilities().flying || (mover != MoverType.SELF && mover != MoverType.PLAYER)) return movement;

        Vec3 local = bc$toVanilla(movement);
        double depth = player.maxUpStep();
        if (local.y > 0 || depth <= 0 || local.horizontalDistanceSqr() < 1.0E-12) return movement;

        for (int i = 0; i < 32; i++) {
            Vec3 offset = bc$toWorld(new Vec3(local.x, 0, local.z));
            if (GravityCollision.hasSupport(player, body, offset, depth)) return bc$toWorld(local);
            double x = Math.copySign(Math.max(0, Math.abs(local.x) - 0.05), local.x);
            double z = Math.copySign(Math.max(0, Math.abs(local.z) - 0.05), local.z);
            local = new Vec3(x, local.y, z);
        }
        return bc$toWorld(new Vec3(0, local.y, 0));
    }

    @WrapMethod(
        method = "collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"
    )
    private Vec3 bc$recordGroundContact(
        Vec3 movement,
        Operation<Vec3> original
    ) {
        if (!bc$insideGravityMove || bc$movementResult != null) {
            return original.call(movement);
        }

        var body = bc$body();

        if (body == null) {
            return original.call(movement);
        }

        var entity = (Entity) (Object) this;

        bc$movementResult = GravityCollision.collide(
            entity,
            body,
            movement
        );

        return bc$movementResult.movement();
    }

    @WrapOperation(
        method = "move",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;setOnGroundWithMovement(ZLnet/minecraft/world/phys/Vec3;)V"
        )
    )
    public void bc$applyGroundContact(Entity instance, boolean onGround, Vec3 movement, Operation<Void> original) {
        var collision = bc$movementResult;
        if (collision == null) {
            bc$groundNormal = null;
            original.call(instance, onGround, movement);
            return;
        }

        Vec3 up = bc$toWorld(new Vec3(0, 1, 0));

        instance.horizontalCollision = collision.hitWall(up);
        instance.verticalCollision = collision.hitVertical(up);
        instance.verticalCollisionBelow = collision.grounded();

        bc$groundNormal = collision.grounded() ? collision.supportNormal(up) : null;
        original.call(instance, collision.grounded(), movement);
        instance.setDeltaMovement(collision.clipVelocity(instance.getDeltaMovement()));
    }

    @WrapOperation(
        method = "move",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(DDD)V"
        ),
        require = 0
    )
    private void bc$keepVelocityInContactPlane(Entity instance, double x, double y, double z, Operation<Void> original) {
        if (bc$movementResult == null) original.call(instance, x, y, z);
    }

    @WrapOperation(
        method = "move",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;checkFallDamage(DZLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V"
        ),
        require = 0
    )
    private void bc$gravityFallDamage(
        Entity instance, double height, boolean onGround, BlockState state, BlockPos pos, Operation<Void> original
    ) {
        var collision = bc$movementResult;
        original.call(instance, collision == null ? height : bc$toVanilla(collision.movement()).y, onGround, state, pos);
    }

    @WrapOperation(
        method = "checkSupportingBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;findSupportingBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/Optional;"
        )
    )
    public Optional<BlockPos> bc$findSupportingBlockAlongGravity(
        Level instance,
        Entity entity,
        AABB slab,
        Operation<Optional<BlockPos>> original
    ) {
        var body = bc$body();
        if (body == null) return original.call(instance, entity, slab);

        Vec3 normal = bc$groundNormal == null ? body.up : bc$groundNormal;

        return original.call(instance, entity, bc$supportSlab(body.bounds, normal));
    }

    @Unique
    private static AABB bc$supportSlab(AABB box, Vec3 normal) {
        double depth = 1.0E-3;

        if (Math.abs(normal.x) > 0.99999) {
            double face = normal.x > 0 ? box.minX : box.maxX;
            return new AABB(face - depth, box.minY, box.minZ, face + depth, box.maxY, box.maxZ);
        }

        if (Math.abs(normal.y) > 0.99999) {
            double face = normal.y > 0 ? box.minY : box.maxY;
            return new AABB(box.minX, face - depth, box.minZ, box.maxX, face + depth, box.maxZ);
        }

        if (Math.abs(normal.z) > 0.99999) {
            double face = normal.z > 0 ? box.minZ : box.maxZ;
            return new AABB(box.minX, box.minY, face - depth, box.maxX, box.maxY, face + depth);
        }

        return box.move(normal.scale(-depth));
    }

    @ModifyReturnValue(method = "getBlockPosBelowThatAffectsMyMovement", at = @At("RETURN"))
    private BlockPos bc$groundFrictionBlock(BlockPos vanilla) {
        var body = bc$body();

        if (body == null || !onGround()) return vanilla;

        return bc$supportingPos(body, 0.05);
    }

    @ModifyReturnValue(method = "getOnPos(F)Lnet/minecraft/core/BlockPos;", at = @At("RETURN"))
    public BlockPos bc$gravityAwareOnPos(BlockPos vanilla, @Local(argsOnly = true) float yOffset) {
        var body = bc$body();
        return body == null ? vanilla : bc$supportingPos(body, yOffset);
    }

    @Unique
    private BlockPos bc$supportingPos(GravityCollision.Body body, double distance) {
        if (bc$groundNormal != null && mainSupportingBlockPos.isPresent()) {
            return mainSupportingBlockPos.get();
        }
        return BlockPos.containing(body.feet.subtract(body.up.scale(distance)));
    }

    @Override
    public Quaternionf bc$getDisplayRotation() {
        return bc$displayRotation;
    }

    @Override
    public Vector3dc bc$getDisplayOffset() {
        return bc$displayOffset;
    }

    @Override
    public void bc$updateDisplayRotation() {
        var target = bc$getFrame();
        var now = System.nanoTime();

        if (bc$lastDisplayUpdateNanos == -1) {
            bc$displayRotationIntermediary.set(target);
            bc$displayRotationIntermediary.get(bc$displayRotation);
            bc$lastDisplayUpdateNanos = now;

            return;
        }

        var dt = (now - bc$lastDisplayUpdateNanos) * 1.0E-9;

        bc$lastDisplayUpdateNanos = now;
        bc$displayRotationIntermediary.slerp(target, 1.0 - Math.exp(-GravitySettings.getOrientationRate() * dt));
        bc$displayRotationIntermediary.get(bc$displayRotation);
    }

    @Override
    public void bc$updateDisplayOffset(float partialTick) {
        bc$displayRotation.transform(0.0, eyeHeight, 0.0, bc$displayOffset);
    }
}
