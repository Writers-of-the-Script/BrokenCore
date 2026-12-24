package net.thebrokenscript.brokencore.impl.mixin.client.features.shader;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.shaders.Program;
import kotlin.Triple;import kotlin.Unit;
import kotlin.text.Regex;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.thebrokenscript.brokencore.api.client.shader.injector.CoreShaderInjector;
import net.thebrokenscript.brokencore.api.client.shader.injector.ShaderInjectors;
import net.thebrokenscript.brokencore.api.client.shader.injector.UniformType;
import org.joml.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;

@Mixin(ShaderInstance.class)
public class ShaderInstanceMixin {
    @Unique
    private static final Regex bc$versionPattern = new Regex("# *version .*\\n?");

    @ModifyArgs(
        method = "getOrCreate",
        at = @At(value = "INVOKE", ordinal = 0, target = "Lcom/mojang/blaze3d/shaders/Program;compileShader(Lcom/mojang/blaze3d/shaders/Program$Type;Ljava/lang/String;Ljava/io/InputStream;Ljava/lang/String;Lcom/mojang/blaze3d/preprocessor/GlslPreprocessor;)Lcom/mojang/blaze3d/shaders/Program;")
    )
    private static void bc$injectShaders(Args args, @Local(argsOnly = true) Program.Type type, @Local(argsOnly = true) String name) {

        // because there is ways to add more enum entries via asm/mixin
        if (!(type == Program.Type.FRAGMENT || type == Program.Type.VERTEX)) return;
        final InputStream stream = args.get(2);

        CoreShaderInjector injector;
        if (type == Program.Type.FRAGMENT) injector = ShaderInjectors.getCoreFragment(name);
        else injector = ShaderInjectors.getCoreVertex(name);
        if (injector == null) return;
        try {

            var str = new String((stream.readAllBytes()));
            final var builder = new StringBuilder();
            final var startIndex = bc$versionPattern.find(str, 0);
            injector.forEachUniform((n, t, val) -> {
                builder.append("\nuniform ").append(t.getGlslName()).append(";");
                return Unit.INSTANCE;
            });
            injector.forEachUniformWithSamplers((n, t, val) -> {
                builder.append("\nuniform ").append(t.getGlslName()).append(";");
                return Unit.INSTANCE;
            });
            if (startIndex == null) str = builder + str + '\n';
            else {
                final var a = str.substring(0, startIndex.getRange().getEndInclusive());
                final var b = str.substring(startIndex.getRange().getEndInclusive());
                str = a + builder + '\n' + b;
            }

            final var injected = injector.inject(str);
            final var newStream = new ByteArrayInputStream(injected.getBytes());
            args.set(2, newStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
