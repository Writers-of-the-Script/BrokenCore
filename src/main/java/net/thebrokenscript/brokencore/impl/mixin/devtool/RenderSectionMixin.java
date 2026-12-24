package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.RenderSectionDebugExt;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@Mixin(SectionRenderDispatcher.RenderSection.class)
public class RenderSectionMixin implements RenderSectionDebugExt {
    @Shadow @Final public AtomicReference<SectionRenderDispatcher.CompiledSection> compiled;
    @Unique
    private final AtomicReference<SectionRenderDispatcher.RenderSection.@Nullable CompileTask> bc$currentCompileTask = new AtomicReference<>(
        null);

    @Override
    public boolean bc$hasCompileTaskScheduled() {
        return bc$currentCompileTask.get() != null;
    }

    @Override
    public SectionRenderDispatcher.CompiledSection bc$getCompiled() {
        return this.compiled.get();
    }

    @WrapOperation(
        method = "rebuildSectionAsync",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher;schedule(Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection$CompileTask;)V"
        )
    )
    public void bc$captureAsyncCompileTask(
        SectionRenderDispatcher instance,
        SectionRenderDispatcher.RenderSection.CompileTask task,
        Operation<Void> original
    ) {
        bc$currentCompileTask.set(task);
        original.call(instance, task);
    }

    @WrapOperation(
        method = "compileSync",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection$CompileTask;doTask(Lnet/minecraft/client/renderer/SectionBufferBuilderPack;)Ljava/util/concurrent/CompletableFuture;"
        )
    )
    public CompletableFuture<SectionRenderDispatcher.SectionTaskResult> bc$captureSyncCompileTask(
        SectionRenderDispatcher.RenderSection.CompileTask instance,
        SectionBufferBuilderPack sectionBufferBuilderPack,
        Operation<CompletableFuture<SectionRenderDispatcher.SectionTaskResult>> original
    ) {
        bc$currentCompileTask.set(instance);

        return original.call(instance, sectionBufferBuilderPack);
    }
}
