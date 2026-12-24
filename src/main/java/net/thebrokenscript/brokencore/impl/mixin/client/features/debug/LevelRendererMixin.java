package net.thebrokenscript.brokencore.impl.mixin.client.features.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.thebrokenscript.brokencore.api.debug.Debugger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Inject(method = "renderDebug", at = @At(value = "HEAD"))
    private void brokencore$renderCustomDebug(PoseStack poseStack, MultiBufferSource buffer, Camera camera, CallbackInfo ci) {
        Debugger.INSTANCE.render(poseStack, buffer);
    }
}
