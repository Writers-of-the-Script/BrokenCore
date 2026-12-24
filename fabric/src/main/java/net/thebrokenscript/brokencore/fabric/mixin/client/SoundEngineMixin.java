package net.thebrokenscript.brokencore.fabric.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.SoundBuffer;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.thebrokenscript.brokencore.api.media.sound.FancyEntitySoundInstance;
import net.thebrokenscript.brokencore.api.media.sound.FancyPositionedSoundInstance;
import net.thebrokenscript.brokencore.api.media.sound.FancySoundInstance;
import net.thebrokenscript.brokencore.impl.mixin.client.features.sounds.ChannelAccessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Shadow private boolean loaded;
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    // This is so incredibly dumb and I hate it. Maybe there's a better way, but I can't be fucked to figure it out right now.
    // I'm tired and I just want this to work.
    // Once this is open source someone please PR a better solution, I hate this.
    // - Redstone
    @Unique private static final Map<Integer, SoundInstance> bc$channelToInstance = new HashMap<>();

    @WrapOperation(
        method = "play",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
        )
    )
    public <K, V> V bc$setChannelToInstance(Map<K, V> instance, K k, V v, Operation<V> original) {
        if (k instanceof SoundInstance si && v instanceof ChannelAccess.ChannelHandle ch) {
            ch.execute((c) -> bc$channelToInstance.put(((ChannelAccessor) c).bc$getSource(), si));
        }

        return original.call(instance, k, v);
    }

    @Inject(
        method = "stopAll",
        at = @At("TAIL")
    )
    public void bc$clearChannelToInstance(CallbackInfo ci) {
        if (this.loaded) bc$channelToInstance.clear();
    }

    @WrapOperation(
        method = "tickNonPaused",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Options;getSoundSourceVolume(Lnet/minecraft/sounds/SoundSource;)F"
        )
    )
    public float bc$removeFromOtherMapWhenRemoved(
        Options instance,
        SoundSource category,
        Operation<Float> original,
        @Local SoundInstance snd
    ) {
        if (snd instanceof FancySoundInstance || snd instanceof FancyEntitySoundInstance || snd instanceof FancyPositionedSoundInstance)
            return 1f; // it's not used outside of the stop check lol

        float orig = original.call(instance, category);

        if (orig <= 0f) {
            var ch = instanceToChannel.get(snd);

            if (ch != null) ch.execute(c -> bc$channelToInstance.remove(((ChannelAccessor) c).bc$getSource()));
        }

        return orig;
    }

    @WrapOperation(
        method = "tickNonPaused",
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/sounds/SoundEngine;shouldLoopManually(Lnet/minecraft/client/resources/sounds/SoundInstance;)Z"
            ),
            to = @At(
                value = "INVOKE",
                target = "Lorg/slf4j/Logger;debug(Lorg/slf4j/Marker;Ljava/lang/String;Ljava/lang/Object;)V"
            )
        ),
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Iterator;remove()V"
        )
    )
    public void bc$removeFromOtherMapWhenRemoved2ElectricBoogaloo(
        Iterator<Map.Entry<SoundInstance, ChannelAccess.ChannelHandle>> instance,
        Operation<Void> original,
        @Local SoundInstance snd
    ) {
        var ch = instanceToChannel.get(snd);

        if (ch != null) ch.execute(c -> bc$channelToInstance.remove(((ChannelAccessor) c).bc$getSource()));

        original.call(instance);
    }

    @WrapOperation(
        method = "method_19754",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/SoundEngine;calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F"
        )
    )
    private static float bc$fixVolumeStop(SoundEngine instance, SoundInstance sound, Operation<Float> original) {
        float orig = original.call(instance, sound);

        if (sound instanceof FancySoundInstance || sound instanceof FancyEntitySoundInstance) {
            if (orig == 0f) return -1f;
        }

        return orig;
    }

    @WrapOperation(
        method = "method_19750",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/audio/Channel;stop()V")
    )
    private static void bc$fixVolumeNegativeStop(Channel instance, Operation<Void> original,
                                                 @Local(argsOnly = true) float value) {
        if (value == -1f) instance.setVolume(0f);
        else original.call(instance);
    }

    @Inject(
        method = "method_19755",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/Channel;attachBufferStream(Lnet/minecraft/client/sounds/AudioStream;)V"
        )
    )
    private static void bc$fireChannelReadyStreamed(AudioStream audioStream, Channel channel, CallbackInfo ci) {
        var p_sound = bc$channelToInstance.get(((ChannelAccessor) channel).bc$getSource());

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
        method = "method_19752",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/Channel;attachStaticBuffer(Lcom/mojang/blaze3d/audio/SoundBuffer;)V"
        )
    )
    private static void bc$fireChannelReadyStatic(SoundBuffer soundBuffer, Channel channel, CallbackInfo ci) {
        var p_sound = bc$channelToInstance.get(((ChannelAccessor) channel).bc$getSource());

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
