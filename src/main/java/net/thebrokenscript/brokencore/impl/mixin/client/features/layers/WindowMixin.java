package net.thebrokenscript.brokencore.impl.mixin.client.features.layers;

import com.mojang.blaze3d.platform.Window;
import net.thebrokenscript.brokencore.api.render.BufferStateShard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowMixin {


    @Inject(
        method = "onFramebufferResize",
        at = @At(
            value = "TAIL"
        )
    )
    public void bc$updateBufferShards(long window, int framebufferWidth, int framebufferHeight, CallbackInfo ci) {
        BufferStateShard.Companion.getShards().forEach( (it) -> it.invoke(framebufferWidth, framebufferHeight));
    }
}
