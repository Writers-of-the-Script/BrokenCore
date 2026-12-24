package net.thebrokenscript.brokencore.impl.mixin.features.fluidcontrol;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.thebrokenscript.brokencore.api.blocks.FluidControls;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlowingFluid.class)
public class FlowingFluidMixin {
    @Inject(method = "canPassThroughWall", at = @At("HEAD"), cancellable = true)
    public void bc$applyCanFlow(
        Direction direction,
        BlockGetter level,
        BlockPos pos,
        BlockState state,
        BlockPos spreadPos,
        BlockState spreadState,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (spreadState.getBlock() instanceof FluidControls fc) {
            if (!fc.canFlow(level, (FlowingFluid) (Object) this, direction, spreadPos, spreadState))
                cir.setReturnValue(false);
        }
    }
}
