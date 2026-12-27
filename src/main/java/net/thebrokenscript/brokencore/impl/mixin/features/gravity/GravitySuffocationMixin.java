package net.thebrokenscript.brokencore.impl.mixin.features.gravity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.thebrokenscript.brokencore.api.collision.OBB;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class GravitySuffocationMixin {
    @Inject(
        method = "isInWall",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;ofSize(Lnet/minecraft/world/phys/Vec3;DDD)Lnet/minecraft/world/phys/AABB;"),
        cancellable = true
    )
    private void bc$checkEyePlane(CallbackInfoReturnable<Boolean> cir) {
        var entity = (Entity) (Object) this;
        var frame = ((EntityGravityExt) entity).bc$getFrame();

        if (Math.abs(frame.x()) <= 1.0E-8 && Math.abs(frame.z()) <= 1.0E-8) return;

        double width = entity.getBbWidth() * 0.8F;

        var eyes = new OBB(AABB.ofSize(entity.getEyePosition(), width, 1.0E-6, width), frame);
        var level = entity.level();
        var bounds = eyes.enclosingAabb();

        var min = BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ);
        var max = BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ);

        for (var pos : BlockPos.betweenClosed(min, max)) {
            var state = level.getBlockState(pos);

            if (!state.isAir() && state.isSuffocating(level, pos)
                && eyes.intersects(state.getCollisionShape(level, pos), pos)) {
                cir.setReturnValue(true);
                return;
            }
        }

        cir.setReturnValue(false);
    }
}
