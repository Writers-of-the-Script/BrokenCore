package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(NearestVisibleLivingEntities.class)
public interface NearestVisibleLivingEntitiesAccessor {
    @Accessor("nearbyEntities")
    List<LivingEntity> bc$nearbyEntities();
}
