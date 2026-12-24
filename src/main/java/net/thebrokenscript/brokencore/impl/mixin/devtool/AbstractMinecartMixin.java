package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.EntitySpeedDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMinecart.class)
public class AbstractMinecartMixin {
    @Inject(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/vehicle/AbstractMinecart;checkBelowWorld()V"
        )
    )
    public void bc$updateMinecartSpeed(CallbackInfo ci) {
        ((EntitySpeedDebugExt) this).bc$computeSpeed();
    }
}
