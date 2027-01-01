package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.pathfinder.*;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.PathFinderDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

@Mixin(PathFinder.class)
public class PathFinderMixin implements PathFinderDebugExt {
    @Shadow @Final private BinaryHeap openSet;
    @Unique private Set<Node> bc$closedSet;
    @Unique private boolean bc$isCapturingDebug;

    @Unique private BooleanSupplier bc$captureDebug;

    @Override
    public void bc$setCaptureDebug(final BooleanSupplier captureDebug) {
        this.bc$captureDebug = captureDebug;
    }

    @Inject(
        method = "findPath(Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/world/level/pathfinder/Node;Ljava/util/Map;FIF)Lnet/minecraft/world/level/pathfinder/Path;",
        at = @At("HEAD")
    )
    public void bc$setupDebugTracking(
        ProfilerFiller profiler,
        Node p_node,
        Map<Target, BlockPos> targetPos,
        float maxRange,
        int accuracy,
        float searchDepthMultiplier,
        CallbackInfoReturnable<Path> cir
    ) {
        if (bc$captureDebug != null) {
            bc$isCapturingDebug = this.bc$captureDebug.getAsBoolean();
        } else {
            bc$isCapturingDebug = false;
        }
        bc$closedSet = bc$isCapturingDebug ? new HashSet<>() : Set.of();
    }

    @WrapOperation(
        method = "findPath(Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/world/level/pathfinder/Node;Ljava/util/Map;FIF)Lnet/minecraft/world/level/pathfinder/Path;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/pathfinder/Node;distanceTo(Lnet/minecraft/world/level/pathfinder/Node;)F"
        )
    )
    public float bc$recordNode(Node instance, Node point, Operation<Float> original) {
        if (bc$isCapturingDebug) {
            bc$closedSet.add(instance);
        }

        return original.call(instance, point);
    }

    @Inject(
        method = "findPath(Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/world/level/pathfinder/Node;Ljava/util/Map;FIF)Lnet/minecraft/world/level/pathfinder/Path;",
        at = @At("RETURN")
    )
    public void bc$savePath(
        ProfilerFiller profiler,
        Node p_node,
        Map<Target, BlockPos> targetPos,
        float maxRange,
        int accuracy,
        float searchDepthMultiplier,
        CallbackInfoReturnable<Path> cir,
        @Local(ordinal = 0) Set<Target> targets
    ) {
        Path path = cir.getReturnValue();

        if (path != null && bc$isCapturingDebug) {
            ((PathAccessor) path).bc$setDebug(this.openSet.getHeap(), bc$closedSet.toArray(Node[]::new), targets);
        }
    }
}
