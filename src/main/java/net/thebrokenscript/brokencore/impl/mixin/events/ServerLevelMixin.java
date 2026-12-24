package net.thebrokenscript.brokencore.impl.mixin.events;

import kotlin.Unit;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.util.VanillaGameEventListeners;
import net.thebrokenscript.brokencore.impl.event.StoryEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerLevel.class, priority = 900)
public abstract class ServerLevelMixin {

    @ModifyArg(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"
        )
    )
    private long bc$onSleepSkip(long newTime) {
        ServerLevel level = (ServerLevel) (Object) this;
        long oldTime = level.getDayTime();

        long skipped = newTime - oldTime;
        if (skipped > 0) {
            StoryEvents.addSkippedTime(skipped);
        }

        return newTime;
    }

    @Inject(method = "gameEvent", at = @At(value = "TAIL", target = "Lnet/minecraft/world/level/gameevent/GameEventListener;handleGameEvent(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/Holder;Lnet/minecraft/world/level/gameevent/GameEvent$Context;Lnet/minecraft/world/phys/Vec3;)Z"))
    private void bc$callListeners(Holder<GameEvent> gameEvent, Vec3 pos, GameEvent.Context context, CallbackInfo ci) {
        final var k = gameEvent.unwrapKey();
        if (k.isEmpty()) return;
        VanillaGameEventListeners.forEachListener(k.get(),unitFunction2 -> {
            gameEvent.unwrapKey().ifPresent(key -> unitFunction2.invoke(context, pos));
            return Unit.INSTANCE;
        });
    }
}
