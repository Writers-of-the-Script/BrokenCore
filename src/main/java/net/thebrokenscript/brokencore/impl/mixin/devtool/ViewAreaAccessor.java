package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(ViewArea.class)
public interface ViewAreaAccessor {
    @Nullable
    @Invoker("getRenderSectionAt")
    SectionRenderDispatcher.RenderSection bc$getRenderSectionAt(BlockPos pos);

    @Accessor("sections")
    SectionRenderDispatcher.RenderSection[] bc$sections();

    @Accessor("viewDistance")
    int bc$viewDistance();

    @Invoker("getSectionIndex")
    int bc$getSectionIndex(int x, int y, int z);
}
