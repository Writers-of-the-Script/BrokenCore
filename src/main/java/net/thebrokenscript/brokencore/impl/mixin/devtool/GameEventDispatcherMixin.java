package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.debug.info.DebugGameEventInfo;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameEventDispatcher.class)
public class GameEventDispatcherMixin {
    @Shadow @Final private ServerLevel level;

    @Inject(
        method = "post",
        at = @At("TAIL")
    )
    public void bc$dispatchDebug(
        Holder<GameEvent> gameEvent,
        Vec3 pos,
        GameEvent.Context context,
        CallbackInfo ci,
        @Local(ordinal = 0) boolean applicable
    ) {
        if (applicable) {
            ((ServerLevelDebugExt) this.level).bc$debugSynchronizers()
                .broadcastEventToTracking(
                    BlockPos.containing(pos),
                    DebugSubscriptions.GAME_EVENTS,
                    new DebugGameEventInfo(gameEvent, pos)
                );
        }
    }
}
