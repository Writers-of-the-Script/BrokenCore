package net.thebrokenscript.brokencore.impl.mixin.features.fake;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.thebrokenscript.brokencore.api.entity.fake_player.ClientCustomPlayerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @ModifyReturnValue(method = "getListedOnlinePlayers", at = @At("RETURN"))
    public Collection<PlayerInfo> tbs$modifyListedOnlinePlayers(Collection<PlayerInfo> original) {
        List<PlayerInfo> proxy = new ArrayList<>(original);

        proxy.addAll(ClientCustomPlayerManager.playerInfos.values());

        return proxy;
    }

    @ModifyReturnValue(method = "getOnlinePlayers", at = @At("RETURN"))
    public Collection<PlayerInfo> tbs$modifyOnlinePlayers(Collection<PlayerInfo> original) {
        List<PlayerInfo> proxy = new ArrayList<>(original);

        proxy.addAll(ClientCustomPlayerManager.playerInfos.values());

        return proxy;
    }

    @ModifyReturnValue(method = "getOnlinePlayerIds", at = @At("RETURN"))
    public Collection<UUID> tbs$modifyOnlinePlayerIds(Collection<UUID> original) {
        List<UUID> proxy = new ArrayList<>(original);

        proxy.addAll(ClientCustomPlayerManager.playerInfos.keySet());

        return proxy;
    }

    @Inject(
        method = "getPlayerInfo(Ljava/lang/String;)Lnet/minecraft/client/multiplayer/PlayerInfo;",
        at = @At("HEAD"),
        cancellable = true
    )
    public void tbs$addFakePlayerInfo(String name, CallbackInfoReturnable<PlayerInfo> cir) {
        PlayerInfo info = ClientCustomPlayerManager.getByName(name);

        if (info != null) cir.setReturnValue(info);
    }

    @Inject(
        method = "getPlayerInfo(Ljava/util/UUID;)Lnet/minecraft/client/multiplayer/PlayerInfo;",
        at = @At("HEAD"),
        cancellable = true
    )
    public void tbs$addFakePlayerInfoUUID(UUID uniqueId, CallbackInfoReturnable<PlayerInfo> cir) {
        PlayerInfo info = ClientCustomPlayerManager.getByUUID(uniqueId);

        if (info != null) cir.setReturnValue(info);
    }
}
