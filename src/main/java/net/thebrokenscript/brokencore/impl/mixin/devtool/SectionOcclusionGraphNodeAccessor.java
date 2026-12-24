package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.renderer.SectionOcclusionGraph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SectionOcclusionGraph.Node.class)
public interface SectionOcclusionGraphNodeAccessor {
    @Accessor("step")
    int bc$step();

    @Invoker("hasSourceDirection")
    boolean bc$hasSourceDirection(int direction);
}
