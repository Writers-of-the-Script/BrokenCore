package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.LayeredDraw;
import net.thebrokenscript.brokencore.impl.debug.gui.screen_options.DebugScreenOverlay;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.GuiDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin implements GuiDebugExt {
    @SuppressWarnings("DeprecatedIsStillUsed") @Shadow @Final @Deprecated private LayeredDraw layers;
    @Unique private DebugScreenOverlay bc$debugScreenOverlay;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$initDebugScreen(Minecraft minecraft, CallbackInfo ci) {
        bc$debugScreenOverlay = new DebugScreenOverlay(minecraft);

        this.layers.add(
            new LayeredDraw().add((gg, deltaTracker) -> {
                if (this.bc$debugScreenOverlay.showDebugScreen()) {
                    this.bc$debugScreenOverlay.render(gg);
                }
            }), () -> !minecraft.options.hideGui
        );
    }

    @Inject(
        method = "onDisconnected",
        at = @At("TAIL")
    )
    public void bc$resetDebugScreen(CallbackInfo ci) {
        bc$debugScreenOverlay.reset();
    }

    @Inject(
        method = "clearCache",
        at = @At("TAIL")
    )
    public void bc$clearChunkCache(CallbackInfo ci) {
        bc$debugScreenOverlay.clearChunkCache();
    }

    @Override
    public DebugScreenOverlay bc$debugScreenOverlay() {
        return bc$debugScreenOverlay;
    }
}
