package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos;
import net.thebrokenscript.brokencore.impl.debug.gizmos.SimpleGizmoCollector;
import net.thebrokenscript.brokencore.impl.debug.gizmos.rendering.DrawableGizmoPrimitives;
import net.thebrokenscript.brokencore.impl.debug.gizmos.rendering.FinalizedGizmos;
import net.thebrokenscript.brokencore.impl.debug.gizmos.rendering.GizmoFeatureRenderer;
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugFact;
import net.thebrokenscript.brokencore.impl.debug.renderer.DebugRenderers;
import net.thebrokenscript.brokencore.impl.debug.renderer.GameTestBlockHighlightRenderer;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.LevelRendererDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements LevelRendererDebugExt {
    @Shadow @Nullable private ClientLevel level;
    @Shadow @Nullable private ViewArea viewArea;
    @Shadow @Final private Minecraft minecraft;
    @Shadow private int lastViewDistance;

    @Shadow
    public abstract int countRenderedSections();

    @Shadow
    public abstract SectionRenderDispatcher getSectionRenderDispatcher();

    @Unique private SimpleGizmoCollector bc$mainThreadGizmos;
    @Unique private SimpleGizmoCollector bc$renderThreadGizmos;
    @Unique @Nullable FinalizedGizmos bc$finalizedGizmos;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$initDebugRenderer(
        Minecraft minecraft,
        EntityRenderDispatcher entityRenderDispatcher,
        BlockEntityRenderDispatcher blockEntityRenderDispatcher,
        RenderBuffers renderBuffers,
        CallbackInfo ci
    ) {
        bc$mainThreadGizmos = new SimpleGizmoCollector();
        bc$renderThreadGizmos = new SimpleGizmoCollector();
    }

    @WrapOperation(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderDebug(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/Camera;)V"
        )
    )
    public void bc$renderDebugGizmos(
        LevelRenderer instance,
        PoseStack poseStack,
        MultiBufferSource buffer,
        Camera camera,
        Operation<Void> original,
        @Local(argsOnly = true) DeltaTracker deltaTracker,
        @Local Frustum frustum
    ) {
        var profiler = Objects.requireNonNull(level).getProfiler();
        var cameraPos = camera.getPosition();

        profiler.popPush("debug");

        //noinspection resource
        bc$collectPerFrameMainThreadGizmos();

        DebugRenderers.emitGizmos(
            frustum,
            cameraPos.x,
            cameraPos.y,
            cameraPos.z,
            deltaTracker.getGameTimeDeltaPartialTick(false)
        );

        bc$extractGizmos();
        bc$finalizeGizmoCollection();

        if (bc$finalizedGizmos != null) {
            // opaque

            GizmoFeatureRenderer.renderGroup(
                poseStack,
                buffer,
                camera,
                bc$finalizedGizmos.standardPrimitives().getOpaque()
            );

            GizmoFeatureRenderer.renderGroup(
                poseStack,
                buffer,
                camera,
                bc$finalizedGizmos.alwaysOnTopPrimitives().getOpaque()
            );

            // translucent

            GizmoFeatureRenderer.renderGroup(
                poseStack,
                buffer,
                camera,
                bc$finalizedGizmos.standardPrimitives().getTranslucent()
            );

            GizmoFeatureRenderer.renderGroup(
                poseStack,
                buffer,
                camera,
                bc$finalizedGizmos.alwaysOnTopPrimitives().getTranslucent()
            );

            if (buffer instanceof MultiBufferSource.BufferSource bs) bs.endBatch();
        }

        original.call(instance, poseStack, buffer, camera);
    }

    @Unique
    private void bc$extractGizmos() {
        bc$addMainThreadGizmos(bc$mainThreadGizmos.drainGizmos());
    }

    @SuppressWarnings("UnusedReturnValue")
    @Unique
    public Gizmos.TemporaryCollection bc$collectPerFrameMainThreadGizmos() {
        return Gizmos.withCollector(bc$mainThreadGizmos);
    }

    @Unique
    public void bc$addMainThreadGizmos(final List<SimpleGizmoCollector.GizmoInstance> mainThreadGizmos) {
        bc$renderThreadGizmos.addTemporaryGizmos(mainThreadGizmos);
    }

    @Unique
    private void bc$finalizeGizmoCollection() {
        DrawableGizmoPrimitives standardPrimitives = new DrawableGizmoPrimitives();
        DrawableGizmoPrimitives alwaysOnTopPrimitives = new DrawableGizmoPrimitives();
        long currentMillis = Util.getMillis();

        for (SimpleGizmoCollector.GizmoInstance instance : bc$renderThreadGizmos.drainGizmos()) {
            instance.gizmo().emit(
                instance.isAlwaysOnTop() ? alwaysOnTopPrimitives : standardPrimitives,
                instance.getAlphaMultiplier(currentMillis)
            );
        }

        bc$finalizedGizmos = new FinalizedGizmos(standardPrimitives, alwaysOnTopPrimitives);
    }

    @Inject(
        method = "setLevel",
        at = @At("TAIL")
    )
    public void bc$resetGizmos(ClientLevel level, CallbackInfo ci) {
        GameTestBlockHighlightRenderer.INSTANCE.clear();
    }

    // impl

    @Override
    public void bc$betterSectionStatistics(final BiConsumer<String, Consumer<DebugFact>> addFact) {
        if (viewArea != null) {
            int totalSections = viewArea.sections.length;
            int rendered = this.countRenderedSections();
            SectionRenderDispatcher sectionRenderDispatcher = this.getSectionRenderDispatcher();

            addFact.accept("Chunk Sections", fact -> fact.value(rendered).text(" / ").value(totalSections));

            if (!this.minecraft.smartCull) {
                addFact.accept("Culling", fact -> fact.value("off"));
            }

            addFact.accept("View Distance", fact -> fact.value(this.lastViewDistance));

            if (sectionRenderDispatcher != null) {
                addFact.accept("To Batch", fact -> fact.value(sectionRenderDispatcher.getToBatchCount()));
                addFact.accept("Avail Buffers", fact -> fact.value(sectionRenderDispatcher.getFreeBufferCount()));
            }
        }
    }
}
