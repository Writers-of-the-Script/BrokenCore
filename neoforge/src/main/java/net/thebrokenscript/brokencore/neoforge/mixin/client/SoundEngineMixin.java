package net.thebrokenscript.brokencore.neoforge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.SoundBuffer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundEngine;
import net.thebrokenscript.brokencore.api.media.sound.FancyEntitySoundInstance;
import net.thebrokenscript.brokencore.api.media.sound.FancyPositionedSoundInstance;
import net.thebrokenscript.brokencore.api.media.sound.FancySoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @WrapOperation(
        method = "lambda$updateCategoryVolume$1",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/SoundEngine;calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F"
        )
    )
    private static float bc$fixVolumeStopStop(SoundEngine instance, SoundInstance sound, Operation<Float> original) {
        float orig = original.call(instance, sound);

        if (sound instanceof FancySoundInstance || sound instanceof FancyEntitySoundInstance || sound instanceof  FancyPositionedSoundInstance) {
            if (orig == 0f) return -1f;
        }

        return orig;
    }

    @Redirect(
        method = "lambda$updateCategoryVolume$0",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/Channel;stop()V"
        )
    )
    private static void bc$fixVolumeNegativeStop(Channel instance, @Local(argsOnly = true) float value) {
        if (value == -1f) instance.setVolume(0f);
        else instance.stop();
    }

    @Inject(
        method = "lambda$play$8",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/Channel;attachBufferStream(Lnet/minecraft/client/sounds/AudioStream;)V"
        )
    )
    private static void bc$fireChannelReadyStreamed(
        AudioStream p_194504_,
        SoundInstance p_sound,
        Channel p_194498_,
        CallbackInfo ci
    ) {
        if (p_sound instanceof FancySoundInstance fsi) {
            fsi.channelReady();
        }

        if (p_sound instanceof FancyEntitySoundInstance fesi) {
            fesi.channelReady();
        }

        if (p_sound instanceof FancyPositionedSoundInstance fpsi) {
            fpsi.channelReady();
        }
    }

    @Inject(
        method = "lambda$play$6",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/Channel;attachStaticBuffer(Lcom/mojang/blaze3d/audio/SoundBuffer;)V"
        )
    )
    private static void bc$fireChannelReadyStatic(
        SoundBuffer p_194501_,
        SoundInstance p_sound,
        Channel p_194495_,
        CallbackInfo ci
    ) {
        if (p_sound instanceof FancySoundInstance fsi) {
            fsi.channelReady();
        }

        if (p_sound instanceof FancyEntitySoundInstance fesi) {
            fesi.channelReady();
        }

        if (p_sound instanceof FancyPositionedSoundInstance fpsi) {
            fpsi.channelReady();
        }
    }
}
