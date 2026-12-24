package net.thebrokenscript.brokencore.impl.mixin.client.features.sounds;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.thebrokenscript.brokencore.api.media.sound.FancyAudioMarker;
import net.thebrokenscript.brokencore.impl.mixinterfaces.ShittyStopChannelsExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.ShittyStopExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mixin(SoundEngine.class)
public class ShittyStopMixin implements ShittyStopExt {
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;
    @Unique private boolean bc$stopFancyAudio = true;

    @Unique
    private static boolean bc$persists(Object sound) {
        return sound instanceof FancyAudioMarker fm && fm.getPersistAcrossDimensions();
    }

    @WrapOperation(method = "stopAll", at = @At(value = "INVOKE", target = "Ljava/util/Map;clear()V"))
    private void bc$wrapMapClear(Map<SoundInstance, ?> instance, Operation<Void> original) {
        if (bc$stopFancyAudio) {
            original.call(instance);
        } else {
            for (var key : Set.copyOf(instance.keySet())) {
                if (!bc$persists(key)) instance.remove(key);
            }
        }
    }

    @WrapOperation(method = "stopAll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/ChannelAccess;clear()V"))
    private void bc$wrapChannelAccessClear(ChannelAccess instance, Operation<Void> original) {
        var extra = (ShittyStopChannelsExt) instance;
        extra.bc$setStopFancyAudio(bc$stopFancyAudio);

        if (!bc$stopFancyAudio) {
            extra.bc$setBlacklist(instanceToChannel.entrySet().stream()
                .filter(it -> bc$persists(it.getKey()))
                .map(Map.Entry::getValue)
                .toList());
        }

        original.call(instance);
    }

    @WrapOperation(method = "stopAll", at = @At(value = "INVOKE", target = "Ljava/util/List;clear()V"))
    private void bc$wrapListClear(List<TickableSoundInstance> instance, Operation<Void> original) {
        if (bc$stopFancyAudio) original.call(instance);
        else instance.removeIf(it -> !bc$persists(it));
    }

    @WrapOperation(method = "stopAll", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Multimap;clear()V"))
    private void bc$wrapMultimapClear(Multimap<SoundSource, SoundInstance> instance, Operation<Void> original) {
        if (bc$stopFancyAudio) {
            original.call(instance);
        } else {
            for (var key : Set.copyOf(instance.keySet())) {
                if (instance.get(key).removeIf(it -> !bc$persists(it))) instance.removeAll(key);
            }
        }
    }

    @WrapOperation(method = "stopAll", at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;"))
    private Collection<ChannelAccess.ChannelHandle> bc$wrapValues(
        Map<SoundInstance, ChannelAccess.ChannelHandle> instance,
        Operation<Collection<ChannelAccess.ChannelHandle>> original
    ) {
        if (bc$stopFancyAudio) return original.call(instance);

        return instance.entrySet().stream()
            .filter(it -> !bc$persists(it.getKey()))
            .map(Map.Entry::getValue)
            .toList();
    }

    @Override
    public boolean bc$stopFancyAudio() {
        return bc$stopFancyAudio;
    }

    @Override
    public void bc$setStopFancyAudio(boolean value) {
        bc$stopFancyAudio = value;
    }
}