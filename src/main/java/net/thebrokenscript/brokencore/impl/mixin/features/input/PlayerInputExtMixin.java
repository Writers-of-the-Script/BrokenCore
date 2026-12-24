package net.thebrokenscript.brokencore.impl.mixin.features.input;

import net.minecraft.server.level.ServerPlayer;
import net.thebrokenscript.brokencore.api.mixinterfaces.PlayerInputExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class PlayerInputExtMixin implements PlayerInputExt {
    @Unique private float bc$strafe;
    @Unique private float bc$forward;
    @Unique private boolean bc$jumping;
    @Unique private boolean bc$sneaking;

    @Inject(
        method = "setPlayerInput",
        at = @At("HEAD")
    )
    public void bc$updatePlayerInput(float strafe, float forward, boolean jumping, boolean sneaking, CallbackInfo ci) {
        bc$strafe = strafe;
        bc$forward = forward;
        bc$jumping = jumping;
        bc$sneaking = sneaking;
    }

    @Override
    public float bc$getStrafe() {
        return bc$strafe;
    }

    @Override
    public float bc$getForward() {
        return bc$forward;
    }

    @Override
    public boolean bc$getJumping() {
        return bc$jumping;
    }

    @Override
    public boolean bc$getSneaking() {
        return bc$sneaking;
    }
}
