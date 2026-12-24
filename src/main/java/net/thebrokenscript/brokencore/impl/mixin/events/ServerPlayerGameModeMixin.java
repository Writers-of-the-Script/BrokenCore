package net.thebrokenscript.brokencore.impl.mixin.events;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

    @Shadow protected ServerLevel level;

    @Shadow @Final protected ServerPlayer player;

    @Inject(
        method = "useItemOn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/advancements/critereon/DefaultBlockInteractionTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;)V"
        ),
        cancellable = true
    )
    public void bc$callBlockInteractionEvent(
        ServerPlayer player,
        Level level,
        ItemStack stack,
        InteractionHand hand,
        BlockHitResult hitResult,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (GameEvent.callCancelable(
            PlayerEvents.INTERACT_BLOCK,
            new PlayerEvents.InteractBlock(player, hitResult, hand)
        )) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }

    @Inject(
        method = "useItemOn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/advancements/critereon/ItemUsedOnLocationTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"
        ),
        cancellable = true
    )
    public void bc$callBlockInteractionEventItem(
        ServerPlayer player,
        Level level,
        ItemStack stack,
        InteractionHand hand,
        BlockHitResult hitResult,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (GameEvent.callCancelable(
            PlayerEvents.INTERACT_BLOCK,
            new PlayerEvents.InteractBlock(player, hitResult, hand)
        )) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }

    @Inject(
        method = "destroyBlock",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$callBlockBreakEvent(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (GameEvent.callCancelable(
            PlayerEvents.BREAK_BLOCK,
            new PlayerEvents.BreakBlock(level, pos, level.getBlockState(pos), player)
        )) cir.cancel();
    }
}
