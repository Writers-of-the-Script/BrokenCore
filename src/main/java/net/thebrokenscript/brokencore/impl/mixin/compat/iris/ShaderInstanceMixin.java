package net.thebrokenscript.brokencore.impl.mixin.compat.iris;

import net.minecraft.client.renderer.ShaderInstance;
import net.thebrokenscript.brokencore.api.platform.PlatformRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShaderInstance.class)
public class ShaderInstanceMixin {
    @SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference"})
    @Inject(
        method = "iris$shouldSkipThis", at = @At("RETURN"), cancellable = true
    )
    public void bc$forceNoSkip(CallbackInfoReturnable<Boolean> cir) {
        if (PlatformRendering.Companion.isCustomShader((ShaderInstance) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
