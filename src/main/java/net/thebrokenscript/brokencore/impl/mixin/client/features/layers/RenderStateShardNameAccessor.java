package net.thebrokenscript.brokencore.impl.mixin.client.features.layers;

import net.minecraft.client.renderer.RenderStateShard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderStateShard.class)
public interface RenderStateShardNameAccessor {
    @Accessor("name")
    String bc$renderTypeName();
}
