package net.thebrokenscript.brokencore.impl.mixin.events;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
public class PlayerListMixin {
    @Inject(
        method = "placeNewPlayer",
        at = @At("TAIL")
    )
    public void bc$playerLoggedIn(
        Connection connection,
        ServerPlayer player,
        CommonListenerCookie cookie,
        CallbackInfo ci
    ) {
        GameEvent.call(PlayerEvents.LOGGED_IN, new PlayerEvents.PlayerData(player));
    }

    @Inject(
        method = "remove",
        at = @At("HEAD")
    )
    public void bc$playerLoggedOut(ServerPlayer player, CallbackInfo ci) {
        GameEvent.call(PlayerEvents.LOGGED_OUT, new PlayerEvents.PlayerData(player));
    }

    @Inject(
        method = "respawn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;setHealth(F)V",
            shift = At.Shift.AFTER
        )
    )
    public void bc$playerRespawn(
        ServerPlayer player,
        boolean keepInventory,
        Entity.RemovalReason reason,
        CallbackInfoReturnable<ServerPlayer> cir
    ) {
        GameEvent.call(PlayerEvents.RESPAWN, new PlayerEvents.PlayerData(player));
    }
}
