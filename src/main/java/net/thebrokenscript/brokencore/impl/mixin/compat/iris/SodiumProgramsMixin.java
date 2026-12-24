package net.thebrokenscript.brokencore.impl.mixin.compat.iris;

import com.google.common.collect.ImmutableSet;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.caffeinemc.mods.sodium.client.gl.GlObject;
import net.caffeinemc.mods.sodium.client.gl.shader.*;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkFogMode;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.impl.CompactChunkVertex;
import net.irisshaders.iris.gl.GLDebug;
import net.irisshaders.iris.gl.blending.AlphaTest;
import net.irisshaders.iris.gl.blending.BufferBlendOverride;
import net.irisshaders.iris.gl.framebuffer.GlFramebuffer;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.pipeline.programs.SodiumPrograms;
import net.irisshaders.iris.pipeline.transform.PatchShaderType;
import net.irisshaders.iris.shaderpack.programs.ProgramFallbackResolver;
import net.irisshaders.iris.shaderpack.programs.ProgramSet;
import net.irisshaders.iris.shaderpack.programs.ProgramSource;
import net.irisshaders.iris.shadows.ShadowRenderTargets;
import net.irisshaders.iris.shadows.ShadowRenderingState;
import net.irisshaders.iris.targets.RenderTargets;
import net.irisshaders.iris.uniforms.custom.CustomUniforms;
import net.minecraft.resources.ResourceLocation;
import net.thebrokenscript.brokencore.api.client.blocks.BCLayerShaders;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import net.thebrokenscript.brokencore.impl.compat.iris.BCIrisShader;
import net.thebrokenscript.brokencore.impl.compat.iris.ProgramSourceGetter;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCPasses;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCTerrainRenderPass;
import org.lwjgl.opengl.GL43C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;
import java.util.function.Supplier;

@Mixin(SodiumPrograms.class)
public abstract class SodiumProgramsMixin {
    @Shadow private boolean hasNormal;
    @Shadow private boolean hasMidBlock;
    @Shadow private boolean hasBlockId;
    @Shadow private boolean hasMidUv;

    @Shadow
    protected abstract List<BufferBlendOverride> createBufferBlendOverrides(ProgramSource source);

    @Shadow
    protected abstract GlFramebuffer createFramebuffer(
        SodiumPrograms.Pass pass,
        ProgramSource source,
        Supplier<ShadowRenderTargets> shadowRenderTargets,
        RenderTargets renderTargets,
        Supplier<ImmutableSet<Integer>> flipState
    );

    @Shadow
    protected abstract SodiumPrograms.Pass mapTerrainRenderPass(TerrainRenderPass pass);

    @Unique private final Map<TerrainRenderPass, GlFramebuffer> bc$extraBuffers = new HashMap<>();
    @Unique private final Map<TerrainRenderPass, GlProgram<ChunkShaderInterface>> bc$extraShaders = new HashMap<>();

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$addExtraBuffers(
        IrisRenderingPipeline pipeline,
        ProgramSet programSet,
        ProgramFallbackResolver resolver,
        RenderTargets renderTargets,
        Supplier<ShadowRenderTargets> shadowRenderTargets,
        CustomUniforms customUniforms,
        CallbackInfo ci
    ) {
        for (var entry : BCPasses.get().entrySet()) {
            var meta = BlockRenderLayers.metadata.get(entry.getKey());
            if (meta == null) continue;

            if (meta.getIrisUsePackProgram() && meta.getMasqueradePass() != null) continue;

            ProgramSource source = ProgramSourceGetter.get(
                BCLayerShaders.shaderFor(entry.getKey()).withPrefix("sodium/"), programSet, meta
            );
            Supplier<ImmutableSet<Integer>> flipState = pipeline::getFlippedAfterPrepare;
            SodiumPrograms.Pass pass;

            try {
                pass = mapTerrainRenderPass(entry.getValue());
            } catch (Exception _ignored) {
                pass = SodiumPrograms.Pass.TERRAIN;
            }

            GlFramebuffer framebuffer = createFramebuffer(pass, source, shadowRenderTargets, renderTargets, flipState);

            bc$extraBuffers.put(entry.getValue(), framebuffer);

            AlphaTest alphaTest = ProgramSourceGetter.getAlphaTest(meta);
            Map<PatchShaderType, String> transformed = new HashMap<>();

            ChunkShaderOptions opts = new ChunkShaderOptions(
                ChunkFogMode.NONE,
                entry.getValue(),
                new CompactChunkVertex()
            );

            ShaderConstants constants = ShaderChunkRendererAccessor.bc$createShaderConstants(opts);

            transformed.put(PatchShaderType.VERTEX, source.getVertexSource().orElseThrow());
            transformed.put(PatchShaderType.FRAGMENT, source.getFragmentSource().orElseThrow());

            String id = entry.getKey().getNamespace() + "_" + entry.getKey().getPath();

            GlProgram<ChunkShaderInterface> shader = bc$createShader(
                entry.getKey(),
                pipeline,
                entry.getValue(),
                source,
                alphaTest,
                customUniforms,
                flipState,
                bc$createGlShaders(id, transformed, constants)
            );

            bc$extraShaders.put(entry.getValue(), shader);
        }
    }

    @Unique
    private GlProgram<ChunkShaderInterface> bc$createShader(
        ResourceLocation name,
        IrisRenderingPipeline pipeline,
        TerrainRenderPass pass,
        ProgramSource source,
        AlphaTest alphaTest,
        CustomUniforms customUniforms,
        Supplier<ImmutableSet<Integer>> flipState,
        Map<PatchShaderType, GlShader> transformed
    ) {
        GlProgram.Builder builder = GlProgram.builder(ResourceLocation.fromNamespaceAndPath(
            name.getNamespace(),
            "chunk_shader_for_" + name.getPath().toLowerCase(Locale.ROOT)
        ));

        for (GlShader shader : transformed.values()) {
            builder.attachShader(shader);
        }

        boolean containsTessellation = source.getTessEvalSource().isPresent();
        GlProgram<ChunkShaderInterface> program;

        try {
            program = this.bc$buildProgram(
                name,
                builder,
                pipeline,
                pass,
                source,
                alphaTest,
                customUniforms,
                flipState,
                containsTessellation
            );
        } finally {
            transformed.values().forEach(GlShader::delete);
        }

        return program;
    }

    @Unique
    private GlProgram<ChunkShaderInterface> bc$buildProgram(
        ResourceLocation name,
        GlProgram.Builder builder,
        IrisRenderingPipeline pipeline,
        TerrainRenderPass pass,
        ProgramSource source,
        AlphaTest alphaTest,
        CustomUniforms customUniforms,
        Supplier<ImmutableSet<Integer>> flipState,
        boolean containsTessellation
    ) {
        return builder.bindAttribute("a_Position", 0)
            .bindAttribute("a_Color", 1)
            .bindAttribute("a_TexCoord", 2)
            .bindAttribute("a_LightAndData", 3)
            .bindAttribute("mc_Entity", 11)
            .bindAttribute("mc_midTexCoord", 12)
            .bindAttribute("at_tangent", 13)
            .bindAttribute("iris_Normal", 10)
            .bindAttribute("at_midBlock", 14)
            .link((shader) -> {
                int handle = ((GlObject) shader).handle();

                GLDebug.nameObject(
                    GL43C.GL_PROGRAM,
                    handle,
                    name.getNamespace().toLowerCase(Locale.ROOT) + "-terrain-" + name.getPath().toLowerCase(Locale.ROOT)
                );

                if (!this.hasNormal) {
                    this.hasNormal = GL43C.glGetAttribLocation(handle, "iris_Normal") != -1;
                }

                if (!this.hasMidBlock) {
                    this.hasMidBlock = GL43C.glGetAttribLocation(handle, "at_midBlock") != -1;
                }

                if (!this.hasBlockId) {
                    this.hasBlockId = GL43C.glGetAttribLocation(handle, "mc_Entity") != -1;
                }

                if (!this.hasMidUv) {
                    this.hasMidUv = GL43C.glGetAttribLocation(handle, "mc_midTexCoord") != -1;
                }

                return new BCIrisShader(
                    name,
                    pipeline,
                    (SodiumPrograms) (Object) this,
                    pass,
                    shader,
                    handle,
                    source.getDirectives().getBlendModeOverride().orElse(null),
                    createBufferBlendOverrides(source),
                    customUniforms,
                    flipState,
                    alphaTest.reference(),
                    containsTessellation
                );
            });
    }

    @Inject(
        method = "getProgram",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$useExtraProgram(
        TerrainRenderPass pass,
        CallbackInfoReturnable<GlProgram<ChunkShaderInterface>> cir
    ) {
        if (ShadowRenderingState.areShadowsCurrentlyBeingRendered()) return;

        GlProgram<ChunkShaderInterface> extra = bc$extraShaders.get(pass);
        if (extra != null) cir.setReturnValue(extra);
    }

    @Inject(
        method = "getFramebuffer",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$useExtraFramebuffer(TerrainRenderPass pass, CallbackInfoReturnable<GlFramebuffer> cir) {
        if (ShadowRenderingState.areShadowsCurrentlyBeingRendered()) return;

        GlFramebuffer extra = bc$extraBuffers.get(pass);
        if (extra != null) cir.setReturnValue(extra);
    }

    @Unique
    private Map<PatchShaderType, GlShader> bc$createGlShaders(
        String passName,
        Map<PatchShaderType, String> transformed,
        ShaderConstants constants
    ) {
        Map<PatchShaderType, GlShader> newMap = new EnumMap<>(PatchShaderType.class);

        for (Map.Entry<PatchShaderType, String> entry : transformed.entrySet()) {
            if (entry.getValue() != null) {
                newMap.put(
                    entry.getKey(), new GlShader(
                        ShaderType.fromGlShaderType(entry.getKey().glShaderType.id),
                        ResourceLocation.fromNamespaceAndPath("iris", "sodium-shader-" + passName),
                        ShaderParser.parseShader(entry.getValue(), constants)
                    )
                );
            }
        }

        return newMap;
    }

    @WrapMethod(method = "mapTerrainRenderPass")
    public SodiumPrograms.Pass bc$mapCustomPassMasquerade(
        TerrainRenderPass pass,
        Operation<SodiumPrograms.Pass> original
    ) {
        if (pass instanceof BCTerrainRenderPass bc) {
            if (bc.getMasqueradePass() != null) {
                return original.call(bc.getMasqueradePass().invoke());
            }

            boolean shadow = ShadowRenderingState.areShadowsCurrentlyBeingRendered();

            if (pass.isTranslucent()) {
                return shadow ? SodiumPrograms.Pass.SHADOW_TRANS : SodiumPrograms.Pass.TRANSLUCENT;
            }
            if (pass.supportsFragmentDiscard()) {
                return shadow ? SodiumPrograms.Pass.SHADOW_CUTOUT : SodiumPrograms.Pass.TERRAIN_CUTOUT;
            }
            return shadow ? SodiumPrograms.Pass.SHADOW : SodiumPrograms.Pass.TERRAIN;
        }

        return original.call(pass);
    }
}
