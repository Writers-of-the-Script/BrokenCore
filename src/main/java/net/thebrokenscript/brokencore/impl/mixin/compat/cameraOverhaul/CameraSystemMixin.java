package net.thebrokenscript.brokencore.impl.mixin.compat.cameraOverhaul;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mirsario.cameraoverhaul.CameraSystem;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CameraSystem.class)
public class CameraSystemMixin {

    @ModifyExpressionValue(method = "onCameraUpdate", at = @At(
        value = "FIELD",
        target = "Lmirsario/cameraoverhaul/configuration/ConfigData$General;enabled:Z",
        opcode = Opcodes.GETFIELD)
    )
    private boolean tbs$disable(boolean original) {
        if (CinematicCamera.isActive()) return false;
        return original;
    }
}
