package net.thebrokenscript.brokencore.impl.mixin.devtool.neighbor_updates;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.NeighborUpdatesDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Consumer;

@Mixin(CollectingNeighborUpdater.SimpleNeighborUpdate.class)
public class SimpleNeighborUpdateMixin implements NeighborUpdatesDebugExt {
    @Shadow @Final private BlockPos pos;

    @Override
    public void bc$forEachUpdatedPos(final Consumer<BlockPos> output) {
        output.accept(this.pos);
    }
}
