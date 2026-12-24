package net.thebrokenscript.brokencore.fabric.mixin.client;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.thebrokenscript.brokencore.fabric.FabricLayerUniforms;
import net.thebrokenscript.brokencore.impl.client.uniforms.VanillaUniformBinding;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ShaderInstance.class)
public abstract class ShaderInstanceLayerUniformsMixin {
    @Unique private List<VanillaUniformBinding> bc$bindings;

    @Inject(method = "setDefaultUniforms", at = @At("TAIL"))
    private void bc$applyLayerUniforms(VertexFormat.Mode mode, Matrix4f frustumMatrix, Matrix4f projectionMatrix,
                                       Window window, CallbackInfo ci) {
        if (bc$bindings == null) bc$bindings = FabricLayerUniforms.bindingsFor((ShaderInstance) (Object) this);
        for (VanillaUniformBinding binding : bc$bindings) binding.set();
    }
}
