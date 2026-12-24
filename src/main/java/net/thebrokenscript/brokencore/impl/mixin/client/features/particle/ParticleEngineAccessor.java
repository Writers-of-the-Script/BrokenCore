package net.thebrokenscript.brokencore.impl.mixin.client.features.particle;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ParticleEngine.class)
public interface ParticleEngineAccessor {
    @Accessor("RENDER_ORDER")
    List<ParticleRenderType> bc$getRenderOrder();
}
