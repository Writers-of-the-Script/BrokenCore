package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.renderer.ViewArea;
import net.minecraft.core.SectionPos;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ViewAreaDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ViewArea.class)
public class ViewAreaMixin implements ViewAreaDebugExt {
    @Unique private int bc$centerSectionX = Integer.MIN_VALUE;
    @Unique private int bc$centerSectionZ = Integer.MIN_VALUE;

    @Inject(
        method = "repositionCamera",
        at = @At("HEAD")
    )
    public void bc$recenterSectionPos(double viewEntityX, double viewEntityZ, CallbackInfo ci) {
        bc$centerSectionX = SectionPos.blockToSectionCoord(viewEntityX);
        bc$centerSectionZ = SectionPos.blockToSectionCoord(viewEntityZ);
    }

    @Override
    public int bc$centerSectionX() {
        return bc$centerSectionX;
    }

    @Override
    public int bc$centerSectionZ() {
        return bc$centerSectionZ;
    }
}
