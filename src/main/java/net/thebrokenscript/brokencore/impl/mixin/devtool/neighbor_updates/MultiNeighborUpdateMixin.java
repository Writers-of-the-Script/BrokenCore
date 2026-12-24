package net.thebrokenscript.brokencore.impl.mixin.devtool.neighbor_updates;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.NeighborUpdatesDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;
import java.util.function.Consumer;

@Mixin(CollectingNeighborUpdater.MultiNeighborUpdate.class)
public class MultiNeighborUpdateMixin implements NeighborUpdatesDebugExt {
    @Shadow @Final @Nullable private Direction skipDirection;

    @Shadow @Final private BlockPos sourcePos;

    @Override
    public void bc$forEachUpdatedPos(final Consumer<BlockPos> output) {
        for (Direction direction : NeighborUpdater.UPDATE_ORDER) {
            if (direction != this.skipDirection) {
                BlockPos neighborPos = this.sourcePos.relative(direction);
                output.accept(neighborPos);
            }
        }
    }
}
