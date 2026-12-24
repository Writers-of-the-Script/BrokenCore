package net.thebrokenscript.brokencore.neoforge.mixin.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import kotlin.Triple;
import kotlin.Unit;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.thebrokenscript.brokencore.api.client.shader.injector.CoreShaderInjector;
import net.thebrokenscript.brokencore.api.client.shader.injector.ShaderInjectors;
import net.thebrokenscript.brokencore.api.client.shader.injector.UniformType;
import org.joml.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.HashSet;

@Mixin(ShaderInstance.class)
public class ShaderInstanceMixin {
    @ModifyExpressionValue(
        method = "<init>(Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/VertexFormat;)V",
        at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/util/GsonHelper;getAsJsonArray(Lcom/google/gson/JsonObject;Ljava/lang/String;Lcom/google/gson/JsonArray;)Lcom/google/gson/JsonArray;")
    )
    private JsonArray bc$injectShaderSamplers(JsonArray original, @Local(argsOnly = true) ResourceLocation name) {
        final HashSet<String> existing = HashSet.newHashSet(10);
        final CoreShaderInjector vertex = ShaderInjectors.getCoreVertex(name.toString());
        if (vertex != null) vertex.forEachSampler(n -> {
            existing.add(n);
            return Unit.INSTANCE;
        });
        final CoreShaderInjector fragment = ShaderInjectors.getCoreFragment(name.toString());
        if (fragment != null) fragment.forEachSampler(n -> {
            existing.add(n);
            return Unit.INSTANCE;
        });
        existing.forEach(n -> {
            final var obj = new JsonObject();
            obj.addProperty("name", n);
            original.add(obj);
        });
        return original;
    }
    @Unique
    private static int bc$getSize(UniformType type, Object value) {
        int size;
        switch (type) {
            case INT, FLOAT -> size = 1;
            case IVEC2, VEC2 -> size = 2;
            case IVEC3, VEC3 -> size = 3;
            case IVEC4, VEC4 -> size = 4;
            case MAT4 -> size = 16;
            case INT_ARRAY -> {
                final var v = (int[]) value;
                size = v.length;
            }
            case FLOAT_ARRAY -> {
                final var v = (float[]) value;
                size = v.length;
            }
            default -> size = 0;
        }
        return size;
    }
    @ModifyExpressionValue(
        method = "<init>(Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/VertexFormat;)V",
        at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/util/GsonHelper;getAsJsonArray(Lcom/google/gson/JsonObject;Ljava/lang/String;Lcom/google/gson/JsonArray;)Lcom/google/gson/JsonArray;")
    )
    private static JsonArray bc$injectShaderUniforms(JsonArray original, @Local(argsOnly = true) ResourceLocation name) {
        final HashMap<String, Triple<UniformType, Object, Integer>> existing = HashMap.newHashMap(10);
        final CoreShaderInjector vertex = ShaderInjectors.getCoreVertex(name.toString());
        if (vertex != null) vertex.forEachUniform((n, type, value) -> {
            existing.putIfAbsent(n, new Triple<>(type, value, bc$getSize(type, value)));
            return Unit.INSTANCE;
        });
        final CoreShaderInjector fragment = ShaderInjectors.getCoreFragment(name.toString());
        if (fragment != null) fragment.forEachUniform((n, type, value) -> {
            existing.putIfAbsent(n, new Triple<>(type, value, bc$getSize(type, value)));
            return Unit.INSTANCE;
        });
        existing.forEach((k, n) -> {
            final var obj = new JsonObject();
            final var values = new JsonArray();
            final var v = n.getSecond();

            switch (n.getFirst()) {
                case INT -> values.add((int)v);
                case FLOAT -> values.add((float)v);
                case VEC2 -> {
                    values.add(((Vector2f) v).x);
                    values.add(((Vector2f) v).y);
                }
                case VEC3 -> {
                    values.add(((Vector3f) v).x);
                    values.add(((Vector3f) v).y);
                    values.add(((Vector3f) v).z);
                }
                case VEC4 -> {
                    values.add(((Vector4f) v).x);
                    values.add(((Vector4f) v).y);
                    values.add(((Vector4f) v).z);
                    values.add(((Vector4f) v).w);
                }
                case IVEC2 -> {
                    values.add(((Vector2i) v).x);
                    values.add(((Vector2i) v).y);
                }
                case IVEC3 -> {
                    values.add(((Vector3i) v).x);
                    values.add(((Vector3i) v).y);
                    values.add(((Vector3i) v).z);
                }
                case IVEC4 -> {
                    values.add(((Vector4i) v).x);
                    values.add(((Vector4i) v).y);
                    values.add(((Vector4i) v).z);
                    values.add(((Vector4i) v).w);
                }
                case MAT4 -> {
                    final var arr = ((Matrix4f)v).get(new float[16]);
                    for (int i = 0; i < 16; ++i) values.add(arr[i]);
                }
                case INT_ARRAY -> {
                    final var arr = (int[])v;
                    for (int i = 0; i < ((int[]) v).length; ++i) values.add(arr[i]);
                }
                case FLOAT_ARRAY -> {
                    final var arr = (float[])v;
                    for (int i = 0; i < ((float[]) v).length; ++i) values.add(arr[i]);
                }
            }

            obj.addProperty("name", k);
            obj.addProperty("type", n.getFirst().getTypeName());
            obj.add("values", values);
            obj.addProperty("size", n.getThird());
            original.add(obj);
        });
        return original;
    }
}
