package net.thebrokenscript.brokencore.neoforge.mixin.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ParticleEngine.class)
public interface NeoParticleEngineAccessor {
    @Accessor("providers")
    Map<ResourceLocation, ParticleProvider<?>> bc$getProviders();
}
