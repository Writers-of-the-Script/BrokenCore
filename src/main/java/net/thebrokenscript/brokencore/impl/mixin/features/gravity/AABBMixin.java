package net.thebrokenscript.brokencore.impl.mixin.features.gravity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.collision.OBB;
import net.thebrokenscript.brokencore.api.dsl.PositionUtil;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.AABBExt;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Optional;

// this is the hackiest piece of shit i've ever written in my life
// and if it works i deserve the nobel prize i swear
@Mixin(AABB.class)
public class AABBMixin implements AABBExt {
    @Shadow @Final public double minX;
    @Shadow @Final public double minY;
    @Shadow @Final public double minZ;
    @Shadow @Final public double maxX;
    @Shadow @Final public double maxY;
    @Shadow @Final public double maxZ;

    @Shadow
    @Nullable
    private static Direction getDirection(
        AABB aabb,
        Vec3 start,
        double[] minDistance,
        @org.jspecify.annotations.Nullable Direction facing,
        double deltaX,
        double deltaY,
        double deltaZ
    ) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Unique @Nullable private OBB bc$obb;
    @Unique private boolean bc$gravityBody;
    @Unique @Nullable private Vec3 bc$gravityBodyCenterOffset;

    @Override
    public boolean bc$shouldUseObb() { return bc$obb != null && bc$obb.isRotated(); }

    // This should make it run better I think? - Dominik

    @Override
    public OBB bc$obb() {
        if (bc$obb == null) {
            bc$obb = new OBB(minX, minY, minZ, maxX, maxY, maxZ);
        }
        return bc$obb;
    }

    @Override
    public void bc$setObb(OBB obb) {
        bc$obb = obb;
        bc$gravityBody = false;
        bc$gravityBodyCenterOffset = null;
    }

    @Override
    public boolean bc$isGravityBody() {
        return bc$gravityBody;
    }

    @Override
    public void bc$setGravityBody(OBB obb, Vec3 centerOffset) {
        bc$obb = obb;
        bc$gravityBody = true;
        bc$gravityBodyCenterOffset = centerOffset;
    }

    @Override
    public Vec3 bc$gravityBodyCenterOffset() {
        return bc$gravityBodyCenterOffset == null ? Vec3.ZERO : bc$gravityBodyCenterOffset;
    }

    @Unique
    private void bc$copyTranslatedObb(AABB moved, double x, double y, double z) {
        var obb = bc$obb;
        if (obb == null) return;
        var target = (AABBExt) moved;
        if (bc$gravityBody) {
            if (!target.bc$isGravityBody()) target.bc$setGravityBody(obb.move(x, y, z), bc$gravityBodyCenterOffset());
        } else {
            target.bc$setObb(obb.move(x, y, z));
        }
    }

    @Inject(
        method = "setMinX",
        at = @At("TAIL")
    )
    public void bc$setMinX(double minX, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.withMin(minX, minY, minZ));
    }

    @Inject(
        method = "setMinY",
        at = @At("TAIL")
    )
    public void bc$setMinY(double minY, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.withMin(minX, minY, minZ));
    }

    @Inject(
        method = "setMinZ",
        at = @At("TAIL")
    )
    public void bc$setMinZ(double minZ, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.withMin(minX, minY, minZ));
    }

    @Inject(
        method = "setMaxX",
        at = @At("TAIL")
    )
    public void bc$setMaxX(double maxX, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.withMax(maxX, maxY, maxZ));
    }

    @Inject(
        method = "setMaxY",
        at = @At("TAIL")
    )
    public void bc$setMaxY(double maxY, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.withMax(maxX, maxY, maxZ));
    }

    @Inject(
        method = "setMaxZ",
        at = @At("TAIL")
    )
    public void bc$setMaxZ(double maxZ, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.withMax(maxX, maxY, maxZ));
    }

    @Inject(
        method = "intersects(Lnet/minecraft/world/phys/AABB;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$intersectsAabb(AABB other, CallbackInfoReturnable<Boolean> cir) {
        var otherBox = (AABBExt) other;
        if (bc$shouldUseObb()) {
            var obb = bc$obb();
            cir.setReturnValue(otherBox.bc$shouldUseObb() ? obb.intersects(otherBox.bc$obb()) : obb.intersects(other));
        } else if (otherBox.bc$shouldUseObb()) {
            cir.setReturnValue(otherBox.bc$obb().intersects((AABB) (Object) this));
        }
    }

    @Inject(
        method = "intersects(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$intersectsMinMax(Vec3 min, Vec3 max, CallbackInfoReturnable<Boolean> cir) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(bc$obb.intersects(new OBB(new AABB(min, max))));
            }
        }
    }

    @Inject(
        method = "intersects(DDDDDD)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$intersects(
        double x1,
        double y1,
        double z1,
        double x2,
        double y2,
        double z2,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(bc$obb.intersects(new OBB(x1, y1, z1, x2, y2, z2)));
            }
        }
    }

    @Inject(
        method = "contains(DDD)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$contains(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(bc$obb.contains(new Vector3d(x, y, z)));
            }
        }
    }

    @Inject(
        method = "clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Ljava/util/Optional;",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$clipFromTo(Vec3 from, Vec3 _to, CallbackInfoReturnable<Optional<Vec3>> cir) {
        if (bc$shouldUseObb()) {
            Vector3d res = null;
            if (bc$obb != null) {
                res = bc$obb.raycastLineSegment(PositionUtil.toVector3d(from), PositionUtil.toVector3d(_to));
            }

            if (res != null) cir.setReturnValue(Optional.of(PositionUtil.toVec3(res)));
            else cir.setReturnValue(Optional.empty());
        }
    }

    @Inject(
        method = "getCenter",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$getCenter(CallbackInfoReturnable<Vec3> cir) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(PositionUtil.toVec3(bc$obb.getCenter()));
            }
        }
    }

    @Inject(
        method = "getBottomCenter",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$getBottomCenter(CallbackInfoReturnable<Vec3> cir) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(PositionUtil.toVec3(bc$obb.getSideCenter(OBB.Side.D)));
            }
        }
    }

    @Inject(
        method = "inflate(DDD)Lnet/minecraft/world/phys/AABB;",
        at = @At("TAIL"),
        cancellable = true
    )
    public void bc$inflate(double x, double y, double z, CallbackInfoReturnable<AABB> cir) {
        var obb = bc$obb;
        if (obb == null) return;
        var inflated = obb.inflate(x, y, z);
        if (!bc$gravityBody) {
            ((AABBExt) cir.getReturnValue()).bc$setObb(inflated);
            return;
        }
        var bounds = inflated.enclosingAabb();
        var published = new AABB(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ);
        ((AABBExt) published).bc$setGravityBody(inflated, bc$gravityBodyCenterOffset());
        cir.setReturnValue(published);
    }

    @Inject(
        method = "contract(DDD)Lnet/minecraft/world/phys/AABB;",
        at = @At("TAIL")
    )
    public void bc$contract(double x, double y, double z, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.contract(x, y, z));
    }

    @Inject(
        method = "expandTowards(DDD)Lnet/minecraft/world/phys/AABB;",
        at = @At("TAIL")
    )
    public void bc$expandTowards(double x, double y, double z, CallbackInfoReturnable<AABB> cir) {
        if (!bc$gravityBody && bc$obb != null) ((AABBExt) cir.getReturnValue()).bc$setObb(bc$obb.expandTowards(x, y, z));
    }

    @Inject(
        method = "move(DDD)Lnet/minecraft/world/phys/AABB;",
        at = @At("TAIL")
    )
    public void bc$move(double x, double y, double z, CallbackInfoReturnable<AABB> cir) {
        bc$copyTranslatedObb(cir.getReturnValue(), x, y, z);
    }

    @Inject(
        method = "move(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;",
        at = @At("TAIL")
    )
    public void bc$moveBlockPos(BlockPos pos, CallbackInfoReturnable<AABB> cir) {
        bc$copyTranslatedObb(cir.getReturnValue(), pos.getX(), pos.getY(), pos.getZ());
    }

    @Inject(
        method = "move(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;",
        at = @At("TAIL")
    )
    private void bc$moveVec(Vec3 offset, CallbackInfoReturnable<AABB> cir) {
        if (bc$gravityBody) bc$copyTranslatedObb(cir.getReturnValue(), offset.x, offset.y, offset.z);
    }

    @Inject(
        method = "getMinPosition",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$getMinPosition(CallbackInfoReturnable<Vec3> cir) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(bc$obb.getMinPos());
            }
        }
    }

    @Inject(
        method = "getMaxPosition",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$getMaxPosition(CallbackInfoReturnable<Vec3> cir) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(bc$obb.getMaxPos());
            }
        }
    }

    @Inject(
        method = "intersect",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$intersect(AABB other, CallbackInfoReturnable<AABB> cir) {
        if (!bc$shouldUseObb() && !((AABBExt) other).bc$shouldUseObb()) return;

        var self = (AABB) (Object) this;
        var aMin = self.getMinPosition();
        var aMax = self.getMaxPosition();
        var bMin = other.getMinPosition();
        var bMax = other.getMaxPosition();

        cir.setReturnValue(new AABB(
            Math.max(aMin.x, bMin.x),
            Math.max(aMin.y, bMin.y),
            Math.max(aMin.z, bMin.z),
            Math.min(aMax.x, bMax.x),
            Math.min(aMax.y, bMax.y),
            Math.min(aMax.z, bMax.z)
        ));
    }

    @Inject(
        method = "minmax",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$minmax(AABB other, CallbackInfoReturnable<AABB> cir) {
        if (!bc$shouldUseObb() && !((AABBExt) other).bc$shouldUseObb()) return;

        var self = (AABB) (Object) this;
        var aMin = self.getMinPosition();
        var aMax = self.getMaxPosition();
        var bMin = other.getMinPosition();
        var bMax = other.getMaxPosition();

        cir.setReturnValue(new AABB(
            Math.min(aMin.x, bMin.x),
            Math.min(aMin.y, bMin.y),
            Math.min(aMin.z, bMin.z),
            Math.max(aMax.x, bMax.x),
            Math.max(aMax.y, bMax.y),
            Math.max(aMax.z, bMax.z)
        ));
    }

    @Inject(
        method = "distanceToSqr",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$distanceToSqr(Vec3 vec, CallbackInfoReturnable<Double> cir) {
        if (bc$shouldUseObb()) {
            if (bc$obb != null) {
                cir.setReturnValue(bc$obb.distanceSqr(PositionUtil.toVector3d(vec)));
            }
        }
    }

    @Redirect(
        method = "clip(Ljava/lang/Iterable;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/BlockHitResult;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/AABB;getDirection(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/phys/Vec3;[DLnet/minecraft/core/Direction;DDD)Lnet/minecraft/core/Direction;"
        )
    )
    private static Direction bc$getDirection(
        AABB aabb,
        Vec3 start,
        double[] minDistance,
        Direction facing,
        double deltaX,
        double deltaY,
        double deltaZ
    ) {
        var ext = (AABBExt) aabb;

        if (!ext.bc$shouldUseObb()) {
            return getDirection(aabb, start, minDistance, facing, deltaX, deltaY, deltaZ);
        }

        var hit = ext.bc$obb().rayEntry(PositionUtil.toVector3d(start), new Vector3d(deltaX, deltaY, deltaZ));

        if (hit == null || hit.getFirst() >= minDistance[0]) return facing;

        minDistance[0] = hit.getFirst();

        var n = hit.getSecond();

        return Direction.getNearest(n.x(), n.y(), n.z());
    }
}
