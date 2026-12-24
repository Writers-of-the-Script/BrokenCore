package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

public interface RenderSectionDebugExt {
    boolean bc$hasCompileTaskScheduled();

    SectionRenderDispatcher.CompiledSection bc$getCompiled();
}
