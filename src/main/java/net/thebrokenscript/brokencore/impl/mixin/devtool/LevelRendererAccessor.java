package net.thebrokenscript.brokencore.impl.mixin.devtool;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
    @Accessor("renderedEntities")
    int bc$renderedEntities();

    @Nullable
    @Accessor("viewArea")
    ViewArea bc$viewArea();

    @Accessor("sectionOcclusionGraph")
    SectionOcclusionGraph bc$sectionOcclusionGraph();

    @Accessor("visibleSections")
    ObjectArrayList<SectionRenderDispatcher.RenderSection> bc$visibleSections();

    @Nullable
    @Accessor("capturedFrustum")
    Frustum bc$capturedFrustum();
}
