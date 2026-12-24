package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.CollectingNeighborUpdaterDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.NeighborUpdatesDebugExt;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayDeque;
import java.util.function.Consumer;

@Mixin(CollectingNeighborUpdater.class)
public class CollectingNeighborUpdaterMixin implements CollectingNeighborUpdaterDebugExt {
    @Unique private @Nullable Consumer<BlockPos> bc$debugListener;

    @Override
    public void bc$setDebugListener(final @Nullable Consumer<BlockPos> debugListener) {
        this.bc$debugListener = debugListener;
    }

    @SuppressWarnings("unchecked")
    @WrapOperation(
        method = "runUpdates",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/ArrayDeque;peek()Ljava/lang/Object;"
        )
    )
    public <E> E bc$runDebugUpdates(
        ArrayDeque<CollectingNeighborUpdater.NeighborUpdates> instance,
        Operation<CollectingNeighborUpdater.NeighborUpdates> original
    ) {
        CollectingNeighborUpdater.NeighborUpdates nextUpdates = original.call(instance);

        if (this.bc$debugListener != null) {
            ((NeighborUpdatesDebugExt) nextUpdates).bc$forEachUpdatedPos(this.bc$debugListener);
        }

        return (E) nextUpdates;
    }
}
