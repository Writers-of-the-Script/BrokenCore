package net.thebrokenscript.brokencore.impl.mixin.client.features.sounds;

import com.mojang.blaze3d.audio.Channel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Channel.class)
public interface ChannelAccessor {
    @Accessor("source")
    int bc$getSource();

    @Invoker("create")
    static Channel bc$create() {
        throw new AssertionError();
    }
}
