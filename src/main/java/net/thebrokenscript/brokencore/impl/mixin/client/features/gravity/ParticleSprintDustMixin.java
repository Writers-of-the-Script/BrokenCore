package net.thebrokenscript.brokencore.impl.mixin.client.features.gravity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.gravity.SprintDust;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Particle.class)
public abstract class ParticleSprintDustMixin {
    // xd
    @Shadow protected double xd;
    @Shadow protected double zd;
    @Unique private Vec3 bc$dustUp;

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void bc$captureDustDirection(CallbackInfo ci) {
        if ((Object) this instanceof TerrainParticle) bc$dustUp = SprintDust.SPAWN_UP.get();
    }

    @ModifyExpressionValue(
        method = "tick",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/Particle;gravity:F", opcode = Opcodes.GETFIELD)
    )
    private float bc$applyDustGravity(float gravity) {
        Vec3 up = bc$dustUp;
        if (up == null) return gravity;

        double acceleration = 0.04 * gravity;
        xd -= acceleration * up.x;
        zd -= acceleration * up.z;

        return (float) (gravity * up.y);
    }
}
