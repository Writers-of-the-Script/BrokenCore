package net.thebrokenscript.brokencore.impl.mixin.client.features.cutscene;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.thebrokenscript.brokencore.api.mixinterfaces.CameraExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Unique
    private boolean bc$shouldStopRender() {
        return ((CameraExt) Minecraft.getInstance().gameRenderer.getMainCamera()).getBc$overrides().getActive();
    }

    @Inject(
        method = {
            "renderCameraOverlays",
            "renderCrosshair",
            "renderItemHotbar",
            "renderHotbarAndDecorations",
            "renderExperienceLevel",
            "renderEffects",
            "renderScoreboardSidebar",
            "renderOverlayMessage",
            "renderDemoOverlay",
            "renderTitle",
            "renderTabList"
        },
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$stopOverlays(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (bc$shouldStopRender()) ci.cancel();
    }
}
