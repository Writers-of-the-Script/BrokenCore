package net.thebrokenscript.brokencore.impl.mixin.features.registry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.serialization.Decoder;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.thebrokenscript.brokencore.api.registry.DynamicRegistryInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

// I hate jsons, so much. - Dominik

@Mixin(RegistryDataLoader.class)
public abstract class RegistryDataLoaderMixin {
    @WrapMethod(method = "loadContentsFromManager")
    private static <E> void bc$injectRuntimeEntries(
        ResourceManager resourceManager,
        RegistryOps.RegistryInfoLookup lookup,
        WritableRegistry<E> registry,
        Decoder<E> decoder,
        Map<ResourceKey<?>, Exception> loadingErrors,
        Operation<Void> original) {

        original.call(resourceManager, lookup, registry, decoder, loadingErrors);
        DynamicRegistryInjector.inject(registry, lookup, loadingErrors);
    }
}
