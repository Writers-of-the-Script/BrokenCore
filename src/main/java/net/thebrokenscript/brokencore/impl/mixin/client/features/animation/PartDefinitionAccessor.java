package net.thebrokenscript.brokencore.impl.mixin.client.features.animation;


import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.LevelEntityGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;

@Mixin(PartDefinition.class)
public interface PartDefinitionAccessor {
    @Accessor("children")
    Map<String, PartDefinition> bc$getChildren();
}
