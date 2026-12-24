package net.thebrokenscript.brokencore.impl.mixin.client.features.events;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.ClientWorldEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelBlockChangedMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void bc$blockChanged(BlockPos pos, BlockState old, BlockState now, int flags, CallbackInfo ci) {
        if (old != now) {
            GameEvent.call(
                ClientWorldEvents.BLOCK_CHANGED,
                new ClientWorldEvents.BlockChanged((ClientLevel) (Object) this, pos.immutable(), old, now, flags)
            );
        }
    }
}