package net.thebrokenscript.brokencore.impl.mixin.compat.sodium;

import net.caffeinemc.mods.sodium.client.gl.shader.GlProgram;
import net.caffeinemc.mods.sodium.client.gl.shader.GlShader;
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderConstants;
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderType;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import net.minecraft.resources.ResourceLocation;
import net.thebrokenscript.brokencore.api.client.blocks.BCLayerShaders;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCPasses;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCShaderInterface;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCShaderLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(ShaderChunkRenderer.class)
public class ShaderChunkRendererMixin {
    @Shadow @Final private Map<ChunkShaderOptions, GlProgram<ChunkShaderInterface>> programs;

    @Shadow
    private static ShaderConstants createShaderConstants(ChunkShaderOptions options) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Inject(
        method = "compileProgram",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$keepShaders(
        ChunkShaderOptions options,
        CallbackInfoReturnable<GlProgram<ChunkShaderInterface>> cir
    ) {
        var passes = BCPasses.getReverse();
        ResourceLocation layer = passes.get(options.pass());
        if (layer == null) return;

        ResourceLocation shader = BCLayerShaders.shaderFor(layer).withPrefix("sodium/");
        cir.setReturnValue(programs.computeIfAbsent(options, (_opts) -> bc$createShader(layer, shader, options)));
    }

    @Unique
    private GlProgram<ChunkShaderInterface> bc$createShader(
        ResourceLocation layer, ResourceLocation path, ChunkShaderOptions options
    ) {
        ShaderConstants constants = createShaderConstants(options);
        GlShader vertShader = BCShaderLoader.loadShader(ShaderType.VERTEX, path.withSuffix(".vsh"), constants);
        GlShader fragShader = BCShaderLoader.loadShader(ShaderType.FRAGMENT, path.withSuffix(".fsh"), constants);
        GlProgram<ChunkShaderInterface> program;

        try {
            program = GlProgram.builder(layer)
                .attachShader(vertShader)
                .attachShader(fragShader)
                .bindAttribute("a_Position", 0)
                .bindAttribute("a_Color", 1)
                .bindAttribute("a_TexCoord", 2)
                .bindAttribute("a_LightAndData", 3)
                .bindFragmentData("fragColor", 0)
                .link((s) -> new BCShaderInterface(s, options));
        } finally {
            vertShader.delete();
            fragShader.delete();
        }

        return program;
    }
}
