package net.thebrokenscript.brokencore.neoforge.mixin.client;

import net.minecraft.client.renderer.RenderType;
import net.thebrokenscript.brokencore.impl.client.LiveChunkLayers;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.neoforged.neoforge.client.ChunkRenderTypeSet$IteratorImpl", remap = false)
public abstract class ChunkRenderTypeSetIteratorMixin {
    @Redirect(
        method = "next()Lnet/minecraft/client/renderer/RenderType;",
        at = @At(
            value = "FIELD",
            target = "Lnet/neoforged/neoforge/client/ChunkRenderTypeSet;CHUNK_RENDER_TYPES:[Lnet/minecraft/client/renderer/RenderType;",
            opcode = Opcodes.GETSTATIC
        )
    )
    private RenderType[] bc$liveTypes() {
        return LiveChunkLayers.array();
    }
}