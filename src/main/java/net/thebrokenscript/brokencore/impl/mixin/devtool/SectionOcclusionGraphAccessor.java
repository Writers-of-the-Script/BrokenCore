package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SectionOcclusionGraph.class)
public interface SectionOcclusionGraphAccessor {
    @Invoker("getNode")
    @Nullable SectionOcclusionGraph.Node bc$getNode(SectionRenderDispatcher.RenderSection section);
}
