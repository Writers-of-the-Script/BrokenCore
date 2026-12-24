package net.thebrokenscript.brokencore.impl.mixin.client.features.events;

import net.minecraft.client.Minecraft;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.ClientEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(
        method = "tick",
        at = @At("RETURN")
    )
    public void bc$tickEnd(CallbackInfo ci) {
        GameEvent.call(ClientEvents.INACTIVE_TICK_END, new ClientEvents.Data());
    }
}
