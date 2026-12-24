package compat.net.neoforged.neoforge.mixin;

import net.thebrokenscript.brokencore.api.mixinterfaces.MinecraftExt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin implements MinecraftExt {
    @Unique private GameConfig brokencore$gameConfig;

    @Inject(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/Util;getNanos()J"
            )
    )
    private void brokencore$saveGameConfig(GameConfig gameConfig, CallbackInfo ci) {
        this.brokencore$gameConfig = gameConfig;
    }

    @Override
    public @NotNull GameConfig bc$getGameConfig() {
        return this.brokencore$gameConfig;
    }
}
