package net.thebrokenscript.brokencore.impl.mixin.client.features.sounds;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.resources.ResourceLocation;
import net.thebrokenscript.brokencore.api.mixinterfaces.AudioChannelExt;
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;

@SuppressWarnings("DataFlowIssue")
@Mixin(Channel.class)
public class ChannelExtMixin implements AudioChannelExt {
    @Unique private final HashMap<ResourceLocation, AudioEffect<?>> bc$effects = new HashMap<>();

    @Inject(
        method = "destroy",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/OpenAlUtil;checkALError(Ljava/lang/String;)Z",
            ordinal = 1,
            shift = At.Shift.AFTER
        )
    )
    private void bc$destroyEffects(CallbackInfo ci) {
        for (var effect : bc$effects.values()) effect.destroy();
    }

    @Inject(
        method = "updateStream",
        at = @At("TAIL")
    )
    private void bc$updateEffects(CallbackInfo ci) {
        for (var effect : bc$effects.values()) effect.tick();
    }

    @Override
    public void bc$addEffect(@NotNull AudioEffect<?> effect) {
        bc$effects.put(effect.getId(), effect);

        effect.create((Channel) (Object) this);
        effect.connect((Channel) (Object) this);
    }

    @Override
    public void bc$removeEffect(@NotNull ResourceLocation effect) {
        var inst = bc$effects.remove(effect);

        if (inst != null) inst.destroy();
    }

    @Override
    public boolean bc$hasEffect(@NotNull ResourceLocation effect) {
        return bc$effects.containsKey(effect);
    }

    @Override
    public @NotNull List<@NotNull AudioEffect<?>> bc$getEffects() {
        return bc$effects.values().stream().toList();
    }
}
