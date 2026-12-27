package net.thebrokenscript.brokencore.impl.mixin.client.features.gravity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.gravity.SprintDust;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntitySprintDustMixin {

    @WrapOperation(
        method = "spawnSprintParticle",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(DDD)D"),
        require = 0
    )
    private double bc$keepDustSample(double value, double min, double max, Operation<Double> original) {
        Entity entity = (Entity) (Object) this;
        if (entity.level().isClientSide && SprintDust.tilted((EntityGravityExt) entity)) return value;
        return original.call(value, min, max);
    }

    @WrapOperation(
        method = "spawnSprintParticle",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
        )
    )
    private void bc$spawnDust(
        Level level, ParticleOptions particleData, double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed, Operation<Void> original
    ) {
        Entity entity = (Entity) (Object) this;
        EntityGravityExt gravity = (EntityGravityExt) entity;

        if (!level.isClientSide || !SprintDust.tilted(gravity)) {
            original.call(level, particleData, x, y, z, xSpeed, ySpeed, zSpeed);
            return;
        }

        Vec3 up = gravity.bc$toWorld(SprintDust.UP);
        Vec3 feet = entity.getEyePosition().subtract(up.scale(entity.getEyeHeight()));
        Vec3 sample = new Vec3(x - entity.getX(), y - entity.getY(), z - entity.getZ());
        Vec3 spawn = feet.add(gravity.bc$toWorld(sample));

        Vec3 local = gravity.bc$toVanilla(entity.getDeltaMovement());
        Vec3 kick = gravity.bc$toWorld(new Vec3(-4.0 * local.x, ySpeed, -4.0 * local.z));

        Vec3 previous = SprintDust.SPAWN_UP.get();
        SprintDust.SPAWN_UP.set(up);

        try {
            original.call(level, particleData, spawn.x, spawn.y, spawn.z, kick.x, kick.y, kick.z);
        } finally {
            if (previous == null) SprintDust.SPAWN_UP.remove();
            else SprintDust.SPAWN_UP.set(previous);
        }
    }
}
