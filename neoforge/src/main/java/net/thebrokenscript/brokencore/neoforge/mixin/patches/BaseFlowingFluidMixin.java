package net.thebrokenscript.brokencore.neoforge.mixin.patches;

import net.neoforged.neoforge.fluids.FluidType;
import net.thebrokenscript.brokencore.api.fluids.BaseFlowingFluid;
import net.thebrokenscript.brokencore.neoforge.fluids.FluidMapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseFlowingFluid.class)
public class BaseFlowingFluidMixin {
    @Unique private FluidType bc$cachedFluidType;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$cacheFluidType(BaseFlowingFluid.Properties properties, CallbackInfo ci) {
        bc$cachedFluidType = FluidMapper.INSTANCE.fluidType(properties.getFluidInfo().get());
    }

    // It's expected by other mods
    @SuppressWarnings({ "unused", "AddedMixinMembersNamePattern" })
    @Unique
    public FluidType getFluidType() {
        return bc$cachedFluidType;
    }
}
