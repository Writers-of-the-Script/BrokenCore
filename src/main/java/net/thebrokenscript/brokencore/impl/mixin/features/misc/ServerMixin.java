package net.thebrokenscript.brokencore.impl.mixin.features.misc;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.thebrokenscript.brokencore.api.dsl.SideUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class ServerMixin {
    @Inject(method = "runServer", at = @At("HEAD"))
    private void bc$setServer(CallbackInfo ci) {
        MinecraftServer self = (MinecraftServer) (Object) this;
        SideUtil.setCURRENT_SERVER(self);
        if (self instanceof DedicatedServer) SideUtil.setMC_DEDICATED_SERVER(self);
    }

    @Inject(method = "runServer", at = @At("RETURN"))
    private void bc$clearServer(CallbackInfo ci) {
        SideUtil.setCURRENT_SERVER(null);
    }
}
