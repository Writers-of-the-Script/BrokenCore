package net.thebrokenscript.brokencore.impl.mixin.client.features.sounds;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.audio.Channel;
import net.thebrokenscript.brokencore.api.mixinterfaces.AudioChannelExt;
import net.thebrokenscript.brokencore.api.media.sound.AudioEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Channel.class)
public class ChannelMixin {
    @Unique private int bc$ticksSinceStop = 0;

    @Inject(
        method = "updateStream",
        at = @At("HEAD")
    )
    private void bc$incrementTicks(CallbackInfo ci) {
        bc$ticksSinceStop++;
    }

    @ModifyReturnValue(
        method = "stopped",
        at = @At("RETURN")
    )
    private boolean bc$waitForReverb(boolean original) {
        AudioChannelExt ext = (AudioChannelExt) this;

        boolean hasReverb = ext.bc$hasEffect(AudioEffects.REVERB.getId()) ||
                            ext.bc$hasEffect(AudioEffects.EAX_REVERB.getId())||
                            ext.bc$hasEffect(AudioEffects.ECHO.getId());

        return hasReverb ? original && bc$ticksSinceStop > 160 : original;
    }
}
