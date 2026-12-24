package net.thebrokenscript.brokencore.impl.mixin.client.features.sounds;

import net.minecraft.client.sounds.ChannelAccess;
import net.thebrokenscript.brokencore.impl.mixinterfaces.ShittyStopChannelsExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.ShittyStopExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;

@Mixin(ChannelAccess.class)
public class ShittyStopChannelAccessMixin implements ShittyStopExt, ShittyStopChannelsExt {
    @Unique private boolean bc$stopFancyAudio = true;
    @Unique private Collection<ChannelAccess.ChannelHandle> bc$blacklist;

    @Redirect(
        method = "clear",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Set;forEach(Ljava/util/function/Consumer;)V"
        )
    )
    public void bc$redirectSetForEach(
        Set<ChannelAccess.ChannelHandle> instance,
        Consumer<ChannelAccess.ChannelHandle> consumer
    ) {
        if (bc$stopFancyAudio) {
            instance.forEach(consumer);
        } else {
            instance.stream().filter(it -> !bc$blacklist.contains(it)).forEach(consumer);
        }
    }

    @Redirect(
        method = "clear",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Set;clear()V"
        )
    )
    public void bc$redirectSetClear(Set<ChannelAccess.ChannelHandle> instance) {
        if (bc$stopFancyAudio) {
            instance.clear();
        } else {
            instance.removeIf(it -> !bc$blacklist.contains(it));
        }
    }

    @Override
    public boolean bc$stopFancyAudio() {
        return bc$stopFancyAudio;
    }

    @Override
    public void bc$setStopFancyAudio(boolean value) {
        bc$stopFancyAudio = value;
    }

    @Override
    public void bc$setBlacklist(Collection<ChannelAccess.ChannelHandle> blacklist) {
        bc$blacklist = blacklist;
    }
}
