package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.*;
import net.thebrokenscript.brokencore.impl.debug.info.DebugGameEventListenerInfo;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.debug.sync.LevelDebugSynchronizers;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EuclideanGameEventListenerRegistry.class)
public class EuclideanGameEventListenerRegistryMixin {
    @Shadow @Final private ServerLevel level;

    @Inject(
        method = "register",
        at = @At("TAIL")
    )
    public void bc$registerDebugInfo(GameEventListener listener, CallbackInfo ci) {
        bc$sendDebugInfo(this.level, listener);
    }

    @Unique
    private static void bc$sendDebugInfo(final ServerLevel level, final GameEventListener listener) {
        LevelDebugSynchronizers syncs = ((ServerLevelDebugExt) level).bc$debugSynchronizers();

        if (syncs.hasAnySubscriberFor(DebugSubscriptions.GAME_EVENT_LISTENERS)) {
            DebugGameEventListenerInfo info = new DebugGameEventListenerInfo(listener.getListenerRadius());
            PositionSource listenerSource = listener.getListenerSource();

            if (listenerSource instanceof BlockPositionSource blockSource) {
                syncs.sendBlockValue(
                    ((BlockPositionSourceAccessor) blockSource).bc$pos(),
                    DebugSubscriptions.GAME_EVENT_LISTENERS,
                    info
                );
            } else if (listenerSource instanceof EntityPositionSource entitySource) {
                Entity entity = level.getEntity(((EntityPositionSourceAccessor) entitySource).bc$getUuid());

                if (entity != null) {
                    syncs.sendEntityValue(entity, DebugSubscriptions.GAME_EVENT_LISTENERS, info);
                }
            }
        }
    }
}
