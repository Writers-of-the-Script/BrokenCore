package net.thebrokenscript.brokencore.fabric.mixin.client;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.state.BlockState;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderTypes;
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockHandler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemBlockRenderTypes.class)
public abstract class ItemBlockRenderTypesMixin {

    @Inject(method = "getChunkRenderType", at = @At("HEAD"), cancellable = true)
    private static void bc$customChunkLayer(BlockState state, CallbackInfoReturnable<RenderType> cir) {
        RenderType rt = bc$lookup(state);
        if (rt != null) cir.setReturnValue(rt);
    }

    @Inject(method = "getMovingBlockRenderType", at = @At("HEAD"), cancellable = true)
    private static void bc$customMovingLayer(BlockState state, CallbackInfoReturnable<RenderType> cir) {
        RenderType rt = bc$lookup(state);
        if (rt != null) cir.setReturnValue(rt == RenderType.translucent() ? RenderType.translucentMovingBlock() : rt);
    }

    @Unique
    private static @Nullable RenderType bc$lookup(BlockState state) {
        RenderType custom = BlockRenderTypes.forState(state);
        if (custom != null) return custom;

        var key = state.getBlockHolder().unwrapKey();
        if (key.isEmpty()) return null;

        var fromModel = ClientBlockHandler.renderTypes.get(key.get().location());
        return fromModel != null ? fromModel.invoke() : null;
    }
}
