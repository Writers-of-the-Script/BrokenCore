package net.thebrokenscript.brokencore.neoforge.mixin;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.thebrokenscript.brokencore.neoforge.BCChunkRenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemBlockRenderTypes.class)
public class ItemBlockRenderTypesMixin {
    @Inject(method = "getRenderLayers", at = @At("HEAD"), cancellable = true)
    private static void bc$forceCustomRender(BlockState state, CallbackInfoReturnable<ChunkRenderTypeSet> cir) {
        var rt = BCChunkRenderTypes.get(state);
        if (rt != null) cir.setReturnValue(rt);
    }
}
