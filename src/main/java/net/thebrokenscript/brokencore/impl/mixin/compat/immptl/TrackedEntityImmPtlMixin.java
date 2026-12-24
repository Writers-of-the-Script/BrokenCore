package net.thebrokenscript.brokencore.impl.mixin.compat.immptl;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.impl.debug.sync.LevelDebugSynchronizers;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;
import java.util.function.Predicate;

@Mixin(value = ChunkMap.TrackedEntity.class, priority = 1500, remap = false)
public class TrackedEntityImmPtlMixin {
    @Shadow @Final Entity entity;

    @Unique
    private @Nullable LevelDebugSynchronizers bc$syncs() {
        return this.entity.level() instanceof ServerLevelDebugExt level ? level.bc$debugSynchronizers() : null;
    }

    @TargetHandler(
        mixin = "qouteall.imm_ptl.core.mixin.common.entity_sync.MixinTrackedEntity",
        name = "ip_updateEntityTrackingStatus"
    )
    @WrapOperation(
        method = "@MixinSquared:Handler",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Set;add(Ljava/lang/Object;)Z"
        ),
        remap = false
    )
    private boolean bc$debugAddPairingImmPtl(
        Set<ServerPlayerConnection> seenBy,
        Object connectionObj,
        Operation<Boolean> original
    ) {
        boolean added = original.call(seenBy, connectionObj);
        if (added && connectionObj instanceof ServerPlayerConnection connection) {
            LevelDebugSynchronizers syncs = bc$syncs();
            if (syncs != null) {
                if (seenBy.size() == 1) {
                    syncs.registerEntity(this.entity);
                }
                syncs.startTrackingEntity(connection.getPlayer(), this.entity);
            }
        }
        return added;
    }

    @TargetHandler(
        mixin = "qouteall.imm_ptl.core.mixin.common.entity_sync.MixinTrackedEntity",
        name = "ip_updateEntityTrackingStatus"
    )
    @WrapOperation(
        method = "@MixinSquared:Handler",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Set;removeIf(Ljava/util/function/Predicate;)Z"
        ),
        remap = false
    )
    private boolean bc$debugRemovePairingImmPtl(
        Set<ServerPlayerConnection> seenBy,
        Predicate<ServerPlayerConnection> filter,
        Operation<Boolean> original
    ) {
        boolean removedAny = original.call(seenBy, filter);
        if (removedAny && seenBy.isEmpty()) {
            LevelDebugSynchronizers syncs = bc$syncs();
            if (syncs != null) {
                syncs.dropEntity(this.entity);
            }
        }
        return removedAny;
    }

    @TargetHandler(
        mixin = "qouteall.imm_ptl.core.mixin.common.entity_sync.MixinTrackedEntity",
        name = "ip_onDimensionRemove"
    )
    @Inject(
        method = "@MixinSquared:Handler",
        at = @At("TAIL"),
        remap = false
    )
    private void bc$debugDimensionRemoveImmPtl(CallbackInfo ci) {
        LevelDebugSynchronizers syncs = bc$syncs();
        if (syncs != null) {
            syncs.dropEntity(this.entity);
        }
    }
}