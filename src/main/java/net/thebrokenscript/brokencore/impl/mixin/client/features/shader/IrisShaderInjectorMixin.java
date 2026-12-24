package net.thebrokenscript.brokencore.impl.mixin.client.features.shader;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.irisshaders.iris.gl.blending.AlphaTest;
import net.irisshaders.iris.gl.state.ShaderAttributeInputs;
import net.irisshaders.iris.gl.texture.TextureType;
import net.irisshaders.iris.helpers.Tri;
import net.irisshaders.iris.pipeline.transform.PatchShaderType;
import net.irisshaders.iris.pipeline.transform.TransformPatcher;
import net.irisshaders.iris.shaderpack.texture.TextureStage;
import net.thebrokenscript.brokencore.api.client.shader.injector.IrisShaderInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(value = TransformPatcher.class, remap = false)
public class IrisShaderInjectorMixin {

    @Inject(method = "patchVanilla", at = @At("RETURN"), cancellable = true)
    private static void bc$injectVanilla(String name, String vertex, String geometry, String tessControl, String tessEval, String fragment, AlphaTest alpha, boolean isLines, boolean hasChunkOffset, ShaderAttributeInputs inputs, Object2ObjectMap<Tri<String, TextureType, TextureStage>, String> textureMap, CallbackInfoReturnable<Map<PatchShaderType, String>> cir) {
        IrisShaderInjector.replaceVanilla(name, vertex, fragment, cir);
    }

    @Inject(method = "patchSodium", at = @At("RETURN"), cancellable = true)
    private static void bp$clipSodium(String name, String vertex, String geometry, String tessControl, String tessEval, String fragment, AlphaTest alpha, Object2ObjectMap<Tri<String, TextureType, TextureStage>, String> textureMap, CallbackInfoReturnable<Map<PatchShaderType, String>> cir) {
        IrisShaderInjector.replaceSodium(name, vertex, fragment, cir);
    }

}
