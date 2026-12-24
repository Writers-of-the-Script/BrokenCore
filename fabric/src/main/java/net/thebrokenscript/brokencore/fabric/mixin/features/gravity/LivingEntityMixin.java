package net.thebrokenscript.brokencore.fabric.mixin.features.gravity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * FULL TRANSPARENCY DISCLOSURE
 * <p>
 * This code was created with the ***assistance*** of LLM tools.
 * No code was directly written by an LLM, and LLMs were only used to help me understand the math
 * and theory behind all this stuff, since it's something I didn't know before.
 * I essentially used an LLM as a research aid.
 * (3blue1brown videos were also used to help :D)
 * <p>
 * I understand everything going on in this code, and I wrote it myself after using an LLM for research.
 * This isn't vibe-coded.
 * <p>
 * - Redstone
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements EntityGravityExt {
    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @WrapOperation(
        method = "jumpInLiquid",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;")
    )
    public Vec3 bc$rotateSwimUp(Vec3 instance, double x, double y, double z, Operation<Vec3> original) {
        var world = bc$toWorld(new Vec3(x, y, z));

        return original.call(instance, world.x, world.y, world.z);
    }

    @WrapOperation(
        method = "goDownInWater",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;")
    )
    public Vec3 bc$rotateSwimDown(Vec3 instance, double x, double y, double z, Operation<Vec3> original) {
        var world = bc$toWorld(new Vec3(x, y, z));

        return original.call(instance, world.x, world.y, world.z);
    }
}
