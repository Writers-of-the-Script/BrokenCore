package net.thebrokenscript.brokencore.neoforge.mixin.client;

import net.minecraft.client.renderer.RenderType;
import net.thebrokenscript.brokencore.impl.client.LiveChunkLayers;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(targets = "net.neoforged.neoforge.client.ChunkRenderTypeSet$All", remap = false)
public abstract class ChunkRenderTypeSetAllMixin {
    @Redirect(
        method = {"iterator", "asList"},
        at = @At(
            value = "FIELD",
            target = "Lnet/neoforged/neoforge/client/ChunkRenderTypeSet;CHUNK_RENDER_TYPES_LIST:Ljava/util/List;",
            opcode = Opcodes.GETSTATIC
        )
    )
    private List<RenderType> bc$liveList() {
        return LiveChunkLayers.list();
    }
}