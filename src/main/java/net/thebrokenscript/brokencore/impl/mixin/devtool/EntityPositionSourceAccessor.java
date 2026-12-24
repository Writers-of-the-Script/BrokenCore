package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.world.level.gameevent.EntityPositionSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.UUID;

@Mixin(EntityPositionSource.class)
public interface EntityPositionSourceAccessor {
    @Invoker("getUuid")
    UUID bc$getUuid();
}
