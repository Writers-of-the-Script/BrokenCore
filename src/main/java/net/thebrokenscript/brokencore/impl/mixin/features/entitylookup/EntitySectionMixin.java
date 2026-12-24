package net.thebrokenscript.brokencore.impl.mixin.features.entitylookup;

import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.Visibility;
import net.thebrokenscript.brokencore.api.mixinterfaces.EntityLookupExt;
import net.thebrokenscript.brokencore.api.util.data.ConcurrentClassInstanceMultiMap;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;

@Mixin(EntitySection.class)
public class EntitySectionMixin<T extends EntityAccess> implements EntityLookupExt<T> {
    @Mutable @Shadow @Final private ClassInstanceMultiMap<T> storage;

    @Unique
    private final ConcurrentClassInstanceMultiMap<EntityAccess> bc$byClass = new ConcurrentClassInstanceMultiMap<>(
            EntityAccess.class);

    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void bc$replaceWithConcurrent(Class<T> entityClazz, Visibility chunkStatus, CallbackInfo ci) {
        storage = new ConcurrentClassInstanceMultiMap<>(entityClazz);
    }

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
    private void bc$removeFromClassMap(T entity, CallbackInfoReturnable<Boolean> cir) {
        bc$byClass.remove(entity);
    }

    @Override
    public @NotNull <U extends T> Collection<@NotNull U> bc$getByClass(@NotNull Class<@NotNull U> clazz) {
        return new ArrayList<>(bc$byClass.find(clazz));
    }
}
