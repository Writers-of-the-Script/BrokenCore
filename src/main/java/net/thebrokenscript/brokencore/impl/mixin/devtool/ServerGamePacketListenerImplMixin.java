package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerGamePacketListenerDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerPlayerDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Set;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin implements ServerGamePacketListenerDebugExt {
    @Shadow public ServerPlayer player;

    @Override
    public void bc$handleDebugSubscriptionRequest(final Set<DebugSubscription<?>> subscriptions) {
        ((ServerPlayerDebugExt) this.player).bc$requestDebugSubscriptions(subscriptions);
    }
}
