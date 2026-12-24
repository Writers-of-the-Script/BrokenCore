package net.thebrokenscript.brokencore.fabric.mixin.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.WorldEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public abstract class BlockItemPlaceMixin {
    @WrapOperation(method = "place", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean bc$placeEvent(BlockItem self, BlockPlaceContext ctx, BlockState state, Operation<Boolean> original) {
        if (!ctx.getLevel().isClientSide() && GameEvent.callCancelable(WorldEvents.PLACE_BLOCK,
            new WorldEvents.PlaceBlock(ctx.getClickedPos(), ctx.getLevel(), ctx.getPlayer(), state, false))) {
            return false;
        }
        return original.call(self, ctx, state);
    }
}
