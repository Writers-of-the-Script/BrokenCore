package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.WorldEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelMixin {



    @Inject(method = "removeBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", shift = At.Shift.AFTER))
    private void bc$callEvent(BlockPos pos, boolean isMoving, CallbackInfoReturnable<Boolean> cir) {
        GameEvent.call(
            WorldEvents.REMOVE_BLOCK,
            new WorldEvents.RemoveBlock(
                pos, (Level)((Object)this)
            )
        );
    }
    @Inject(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V", shift = At.Shift.AFTER))
    private void bc$callDestroyEvent(BlockPos pos, boolean dropBlock, Entity entity, int recursionLeft, CallbackInfoReturnable<Boolean> cir) {
        GameEvent.call(
            WorldEvents.REMOVE_BLOCK,
            new WorldEvents.RemoveBlock(
                pos, (Level)((Object)this)
            )
        );
    }


}
