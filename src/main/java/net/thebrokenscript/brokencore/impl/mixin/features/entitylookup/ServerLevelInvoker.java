package net.thebrokenscript.brokencore.impl.mixin.features.entitylookup;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.LevelEntityGetterAdapter;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.thebrokenscript.brokencore.api.mixinterfaces.ServerLevelExt;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// ServerLevelAccessor is a Minecraft class -_-
@Mixin(ServerLevel.class)
public class ServerLevelInvoker implements ServerLevelExt {
    @Shadow
    @Final
    private PersistentEntitySectionManager<Entity> entityManager;

    @Override
    public @NotNull LevelEntityGetterAdapter<Entity> brokencore_getEntities() {
        return (LevelEntityGetterAdapter<Entity>) entityManager.getEntityGetter();
    }
}
