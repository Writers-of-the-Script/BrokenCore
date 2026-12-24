package net.thebrokenscript.brokencore.neoforge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.AABB;
import net.thebrokenscript.brokencore.impl.mixinterfaces.ParticleRenderBoundsExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.RenderBoundsModifier;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Particle.class)
@Debug(export = true)
public abstract class ParticleMixin implements ParticleRenderBoundsExt {

    @Unique
    private RenderBoundsModifier bc$renderBoundsModifier;

    @Override
    public void bc$setRenderBoundsModifier(RenderBoundsModifier modifier) {
        this.bc$renderBoundsModifier = modifier;
    }

    @Override
    public RenderBoundsModifier bc$getRenderBoundsModifier() {
        return this.bc$renderBoundsModifier;
    }
}
