package net.thebrokenscript.brokencore.fabric.mixin.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParticleEngine.class)
public interface FabricParticleEngineAccessor {
    @Accessor("providers")
    Int2ObjectMap<ParticleProvider<?>> bc$getProviders();
}