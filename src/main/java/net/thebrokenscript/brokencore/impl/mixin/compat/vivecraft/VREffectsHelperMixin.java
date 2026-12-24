package net.thebrokenscript.brokencore.impl.mixin.compat.vivecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.thebrokenscript.brokencore.impl.client.OverlayLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vivecraft.client_vr.render.helpers.VREffectsHelper;

@Mixin(VREffectsHelper.class)
public class VREffectsHelperMixin {
    @Shadow @Final private static Minecraft MC;

    @Inject(
        method = "renderFaceOverlay",
        at = @At("HEAD")
    )
    private static void bc$renderOverlayInVR(float partialTick, CallbackInfo ci) {
        var gg = new GuiGraphics(MC, MC.renderBuffers().bufferSource());

        OverlayLayer.INSTANCE.actuallyRender(gg);
    }
}
