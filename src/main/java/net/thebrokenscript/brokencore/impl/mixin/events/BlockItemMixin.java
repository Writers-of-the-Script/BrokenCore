package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents;
import net.thebrokenscript.brokencore.api.event.game.WorldEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    @ModifyReturnValue(method = "placeBlock", at = @At(value = "RETURN"))
    private boolean bc$callEvent(boolean original, @Local(argsOnly = true) BlockPlaceContext ctx, @Local(argsOnly = true) BlockState state) {
        if (original) return !GameEvent.callCancelable(
            PlayerEvents.PLACE_BLOCK,
            new PlayerEvents.PlaceBlock(
                ctx, state
            )
        );
        return false;
    }
}
