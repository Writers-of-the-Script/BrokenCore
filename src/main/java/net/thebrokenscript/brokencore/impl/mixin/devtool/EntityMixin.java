package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.debug.info.DebugEntityBlockIntersection;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.EntitySpeedDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftServerDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntitySpeedDebugExt {
    @Shadow
    public abstract Level level();

    @Shadow private Level level;

    @Shadow
    @Nullable
    public abstract LivingEntity getControllingPassenger();

    @Shadow
    public abstract boolean isAlive();

    @Shadow
    public abstract Vec3 position();

    @Unique private Vec3 bc$lastKnownSpeed = Vec3.ZERO;
    @Unique private @Nullable Vec3 bc$lastKnownPosition;
    @Unique private boolean bc$debugEntityBlockIntersections;

    @Inject(
        method = "checkInsideBlocks",
        at = @At("HEAD")
    )
    public void bc$setupDebugCollisionFlags(CallbackInfo ci) {
        bc$debugEntityBlockIntersections = this.level instanceof ServerLevel serverLevel &&
                                           ((MinecraftServerDebugExt) serverLevel.getServer()).bc$debugSubscribers()
                                               .hasAnySubscriberFor(DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS);
    }

    @WrapOperation(
        method = "checkInsideBlocks",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;entityInside(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V"
        )
    )
    public void bc$debugIntersectionBlocks(
        BlockState instance,
        Level level,
        BlockPos blockPos,
        Entity entity,
        Operation<Void> original
    ) {
        original.call(instance, level, blockPos, entity);

        if (!bc$debugEntityBlockIntersections) return;

        if (instance.isAir()) {
            this.bc$debugBlockIntersection((ServerLevel) this.level(), blockPos, false, false);
        } else {
            this.bc$debugBlockIntersection(
                (ServerLevel) this.level(),
                blockPos,
                true,
                !instance.getFluidState().isEmpty()
            );
        }
    }

    @Unique
    private void bc$debugBlockIntersection(
        final ServerLevel level,
        final BlockPos pos,
        final boolean insideBlock,
        final boolean insideFluid
    ) {
        DebugEntityBlockIntersection type;

        if (insideFluid) {
            type = DebugEntityBlockIntersection.IN_FLUID;
        } else if (insideBlock) {
            type = DebugEntityBlockIntersection.IN_BLOCK;
        } else {
            type = DebugEntityBlockIntersection.IN_AIR;
        }

        ((ServerLevelDebugExt) level).bc$debugSynchronizers()
            .sendBlockValue(pos, DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS, type);
    }

    @Inject(
        method = "baseTick",
        at = @At("HEAD")
    )
    public void bc$updateEntitySpeed(CallbackInfo ci) {
        bc$computeSpeed();
    }

    @Inject(
        method = "reapplyPosition",
        at = @At("HEAD")
    )
    public void bc$reapplyKnownPosition(CallbackInfo ci) {
        this.bc$lastKnownPosition = null;
    }

    @Override
    public void bc$computeSpeed() {
        if (this.bc$lastKnownPosition == null) {
            this.bc$lastKnownPosition = this.position();
        }

        //noinspection DataFlowIssue
        this.bc$lastKnownSpeed = this.position().subtract(this.bc$lastKnownPosition);
        this.bc$lastKnownPosition = this.position();
    }

    @Override
    public Vec3 bc$getKnownSpeed() {
        return this.getControllingPassenger() instanceof Player controller && this.isAlive() ?
               ((EntitySpeedDebugExt) controller).bc$getKnownSpeed() :
               this.bc$lastKnownSpeed;
    }
}
