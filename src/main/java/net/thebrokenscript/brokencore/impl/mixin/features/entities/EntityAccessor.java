package net.thebrokenscript.brokencore.impl.mixin.features.entities;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Invoker("addPassenger")
    void bc$addPassenger(Entity passenger);
}
