package net.thebrokenscript.brokencore.impl.mixin.client.features.sounds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.thebrokenscript.brokencore.api.media.sound.FancyEntitySoundInstance;
import net.thebrokenscript.brokencore.api.media.sound.FancyPositionedSoundInstance;
import net.thebrokenscript.brokencore.api.media.sound.FancySoundInstance;
import net.thebrokenscript.brokencore.impl.mixinterfaces.ShittyStopExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.function.Consumer;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @WrapOperation(
        method = "tickNonPaused",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Options;getSoundSourceVolume(Lnet/minecraft/sounds/SoundSource;)F"
        )
    )
    private float bc$fixNonPaused(Options instance, SoundSource category, Operation<Float> original,
                                  @Local SoundInstance snd) {
        if (snd instanceof FancySoundInstance || snd instanceof FancyEntitySoundInstance)
            return 1f;
        return original.call(instance, category);
    }

    @WrapOperation(
        method = "tickNonPaused",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/ChannelAccess$ChannelHandle;execute(Ljava/util/function/Consumer;)V",
            ordinal = 0
        )
    )
    private void bc$redirectTickChannel(ChannelAccess.ChannelHandle instance, Consumer<Channel> soundConsumer,
                                        Operation<Void> original, @Local TickableSoundInstance tickable) {
        if (!(tickable instanceof FancySoundInstance
            || tickable instanceof FancyEntitySoundInstance
            || tickable instanceof FancyPositionedSoundInstance)) {
            original.call(instance, soundConsumer);
        }
    }

    @Inject(
        method = "stop(Lnet/minecraft/client/resources/sounds/SoundInstance;)V",
        at = @At("TAIL")
    )
    public void bc$applyStopCallback(SoundInstance sound, CallbackInfo ci) {
        if (sound instanceof FancySoundInstance inst) {
            inst.stopHandler$net_thebrokenscript_brokencore_common();
        }

        if (sound instanceof FancyEntitySoundInstance inst) {
            inst.stopHandler$net_thebrokenscript_brokencore_common();
        }

        if (sound instanceof FancyPositionedSoundInstance inst) {
            inst.stopHandler$net_thebrokenscript_brokencore_common();
        }
    }

    @Inject(
        method = "stopAll",
        at = @At("HEAD")
    )
    public void bc$applyStopAllCallback(CallbackInfo ci) {
        if (!((ShittyStopExt) this).bc$stopFancyAudio()) return;

        for (SoundInstance sound : Map.copyOf(instanceToChannel).keySet()) {
            if (sound instanceof FancySoundInstance inst) inst.stopHandler$net_thebrokenscript_brokencore_common();
            if (sound instanceof FancyEntitySoundInstance inst) inst.stopHandler$net_thebrokenscript_brokencore_common();
            if (sound instanceof FancyPositionedSoundInstance inst) inst.stopHandler$net_thebrokenscript_brokencore_common();
        }
    }
}
