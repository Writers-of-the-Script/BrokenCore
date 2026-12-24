package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftServerDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerPlayerDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin implements ServerPlayerDebugExt {
    @Shadow @Final public MinecraftServer server;
    @Unique private Set<DebugSubscription<?>> bc$requestedDebugSubscriptions = Set.of();

    @Inject(
        method = "restoreFrom",
        at = @At("TAIL")
    )
    public void bc$restoreDebugSubscriptions(ServerPlayer that, boolean keepEverything, CallbackInfo ci) {
        this.bc$requestedDebugSubscriptions = ((ServerPlayerDebugExt) that).bc$requestedDebugSubscriptions();
    }

    @Override
    public void bc$requestDebugSubscriptions(final Set<DebugSubscription<?>> subscriptions) {
        this.bc$requestedDebugSubscriptions = Set.copyOf(subscriptions);
    }

    @Override
    public Set<DebugSubscription<?>> bc$debugSubscriptions() {
        return !((MinecraftServerDebugExt) this.server).bc$debugSubscribers()
            .hasRequiredPermissions((ServerPlayer) (Object) this) ? Set.of() : this.bc$requestedDebugSubscriptions;
    }

    @Override
    public Set<DebugSubscription<?>> bc$requestedDebugSubscriptions() {
        return bc$requestedDebugSubscriptions;
    }
}
