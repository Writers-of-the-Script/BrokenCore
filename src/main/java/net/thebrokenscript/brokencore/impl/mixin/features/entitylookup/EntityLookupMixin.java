package net.thebrokenscript.brokencore.impl.mixin.features.entitylookup;

import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;
import net.thebrokenscript.brokencore.api.mixinterfaces.EntityLookupExt;
import net.thebrokenscript.brokencore.api.util.data.ConcurrentClassInstanceMultiMap;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(EntityLookup.class)
public class EntityLookupMixin<T extends EntityAccess> implements EntityLookupExt<T> {
    @Unique
    private final ConcurrentClassInstanceMultiMap<EntityAccess> bc$byClass = new ConcurrentClassInstanceMultiMap<>(
            EntityAccess.class);

    @Inject(
            method = "add",
            at = @At("RETURN")
    )
    private void bc$addToClassMap(T entity, CallbackInfo ci) {
        bc$byClass.add(entity);
    }

    @Inject(
            method = "remove",
            at = @At("RETURN")
    )
    private void bc$removeFromClassMap(T entity, CallbackInfo ci) {
        bc$byClass.remove(entity);
    }

    @Override
    public @NotNull <U extends T> Collection<@NotNull U> bc$getByClass(@NotNull Class<@NotNull U> clazz) {
        return bc$byClass.find(clazz);
    }
}
