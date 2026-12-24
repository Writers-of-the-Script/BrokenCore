package net.thebrokenscript.brokencore.impl.mixin.features.brain;


import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MappedRegistry.class)
public interface RegistryAccessor {
    @Accessor("frozen")
    boolean bc$isFrozen();
}
