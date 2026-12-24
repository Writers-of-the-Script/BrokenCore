package net.thebrokenscript.brokencore.impl.mixin.client.features.layers;

import net.minecraft.client.renderer.RenderStateShard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RenderStateShard.OutputStateShard.class)
public interface OutputStateShardInvoker {
    @Invoker("<init>")
    static RenderStateShard.OutputStateShard bc$newShard(String name, Runnable setup, Runnable clear) {
        throw new AssertionError();
    }

}
