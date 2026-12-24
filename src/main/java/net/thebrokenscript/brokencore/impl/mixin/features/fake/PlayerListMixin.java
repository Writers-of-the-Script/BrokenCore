package net.thebrokenscript.brokencore.impl.mixin.features.fake;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.thebrokenscript.brokencore.api.entity.fake_player.CustomPlayerManager;
import net.thebrokenscript.brokencore.api.entity.fake_player.FakePlayer;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mixin(PlayerList.class)
public class PlayerListMixin {
    @Inject(method = "getPlayerByName", at = @At("HEAD"), cancellable = true)
    public void tbs$getFakeByName(String username, CallbackInfoReturnable<ServerPlayer> cir) {
        ServerPlayer fake = CustomPlayerManager.getByName(username);

        if (fake != null) cir.setReturnValue(fake);
    }

    @Inject(method = "getPlayer", at = @At("HEAD"), cancellable = true)
    public void tbs$getFakeByUUID(UUID playerUUID, CallbackInfoReturnable<ServerPlayer> cir) {
        ServerPlayer fake = CustomPlayerManager.getByUUID(playerUUID);

        if (fake != null) cir.setReturnValue(fake);
    }

    @ModifyReturnValue(method = "getPlayerNamesArray", at = @At("RETURN"))
    public String[] tbs$addFakeNames(String[] original) {
        return ArrayUtils.addAll(original, CustomPlayerManager.names());
    }

    @ModifyReturnValue(method = "getPlayers", at = @At("RETURN"))
    public List<ServerPlayer> tbs$addFakePlayers(List<ServerPlayer> original) {
        List<ServerPlayer> proxy = new ArrayList<>(original);

        proxy.addAll(CustomPlayerManager.customPlayers.values());

        return proxy;
    }

    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    public void tbs$removeFakePlayers(ServerPlayer player, CallbackInfo ci) {
        if (player instanceof FakePlayer) {
            CustomPlayerManager.remove(player.getGameProfile().getId());
            ci.cancel();
        }
    }
}
