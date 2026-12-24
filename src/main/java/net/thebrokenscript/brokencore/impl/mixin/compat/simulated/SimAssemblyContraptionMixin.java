package net.thebrokenscript.brokencore.impl.mixin.compat.simulated;

import dev.simulated_team.simulated.util.assembly.SimAssemblyContraption;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.thebrokenscript.brokencore.api.platform.PlatformUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimAssemblyContraption.class)
public class SimAssemblyContraptionMixin {
    // Useful for debugging
    @Inject(
        method = "movementAllowed",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$allMovable(BlockState state, Level world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!PlatformUtil.Companion.isProduction()) cir.setReturnValue(true);
    }
}
