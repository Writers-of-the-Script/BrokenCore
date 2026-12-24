package net.thebrokenscript.brokencore.neoforge.mixin.devtool;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.gui.GuiLayerManager;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.GuiDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class NeoGuiMixin {
    @SuppressWarnings("UnstableApiUsage") @Shadow @Final private GuiLayerManager layerManager;

    @SuppressWarnings("UnstableApiUsage")
    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$fixNeoForgeLayerBullshittery(Minecraft minecraft, CallbackInfo ci) {
        this.layerManager.add(
            new GuiLayerManager().add(
                ResourceLocation.withDefaultNamespace("custom_debug_overlay"), (gg, deltaTracker) -> {
                    var ov = ((GuiDebugExt) this).bc$debugScreenOverlay();

                    if (ov.showDebugScreen()) {
                        ov.render(gg);
                    }
                }
            ), () -> !minecraft.options.hideGui
        );
    }
}
