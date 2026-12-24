package net.thebrokenscript.brokencore.fabric.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries;
import net.thebrokenscript.brokencore.fabric.PlatformRegistriesImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltInRegistries.class)
public class BuiltInRegistriesMixin {
    @Inject(method = "freeze", at = @At("HEAD"))
    private static void bc$drainRegs(CallbackInfo ci) {
        ((PlatformRegistriesImpl) PlatformRegistries.Companion.getINSTANCE()).drainAll();
    }
}
