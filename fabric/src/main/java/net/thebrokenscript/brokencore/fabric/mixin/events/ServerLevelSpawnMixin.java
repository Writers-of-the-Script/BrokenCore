package net.thebrokenscript.brokencore.fabric.mixin.events;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.EntityEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelSpawnMixin {
    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void bc$spawn(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (GameEvent.callCancelable(EntityEvents.SPAWN, new EntityEvents.Spawn(entity, false))) {
            cir.setReturnValue(false);
        }
    }
}
