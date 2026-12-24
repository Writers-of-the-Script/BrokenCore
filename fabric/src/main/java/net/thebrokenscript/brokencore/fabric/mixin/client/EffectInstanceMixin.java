package net.thebrokenscript.brokencore.fabric.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EffectInstance.class)
public abstract class EffectInstanceMixin {

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/resources/ResourceLocation;withDefaultNamespace(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"
        )
    )
    private static ResourceLocation bc$namespacedProgram(String path, Operation<ResourceLocation> original) {
        return bc$resolve(path, original);
    }

    @WrapOperation(
        method = "getOrCreate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/resources/ResourceLocation;withDefaultNamespace(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"
        )
    )
    private static ResourceLocation bc$namespacedShaderFile(String path, Operation<ResourceLocation> original) {
        return bc$resolve(path, original);
    }

    @Unique
    private static ResourceLocation bc$resolve(String path, Operation<ResourceLocation> original) {
        int colon = path.indexOf(':');
        if (colon < 0) return original.call(path);

        int slash = path.lastIndexOf('/', colon);
        String namespace = path.substring(slash + 1, colon);
        String rebuilt = path.substring(0, slash + 1) + path.substring(colon + 1);
        return ResourceLocation.fromNamespaceAndPath(namespace, rebuilt);
    }
}