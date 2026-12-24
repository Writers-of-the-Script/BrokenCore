package net.thebrokenscript.brokencore.impl.mixin.client.features.level;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.LevelEntityGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientLevel.class)
public interface ClientLevelAccess {
    @Invoker("getEntities")
    LevelEntityGetter<Entity> bc$getEntities();
}
