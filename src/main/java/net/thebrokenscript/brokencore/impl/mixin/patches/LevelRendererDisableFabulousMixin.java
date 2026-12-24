package net.thebrokenscript.brokencore.impl.mixin.patches;

import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.LevelRenderer;
import net.thebrokenscript.brokencore.api.BCApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererDisableFabulousMixin {
    // copied from Iris, we want the same thing anyway

    @Inject(
        method = "onResourceManagerReload",
        at = @At("HEAD"),
        order = 900
    )
    private void bc$disableFabulousGraphicsOnResourceReload(CallbackInfo ci) {
        this.bc$disableFabulousGraphics();
    }

    @Inject(
        method = "allChanged",
        at = @At("HEAD"),
        order = 900
    )
    private void bc$disableFabulousGraphicsOnLevelRendererReload(CallbackInfo ci) {
        this.bc$disableFabulousGraphics();
    }

    @Unique
    private void bc$disableFabulousGraphics() {
        Options options = Minecraft.getInstance().options;
        if (BCApi.FABULOUS_NOT_SUPPORTED) {
            if (options.graphicsMode().get() == GraphicsStatus.FABULOUS) {
                options.graphicsMode().set(GraphicsStatus.FANCY);
            }
        }
    }
}
