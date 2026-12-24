package net.thebrokenscript.brokencore.impl.mixin.features.multipart;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.LevelCallback;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntity;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntityPart;
import net.thebrokenscript.brokencore.impl.mixinterfaces.MultipartServerLevelState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
public abstract class EntityCallbacksMixin implements LevelCallback<Entity> {

    @Inject(
        method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;updateDynamicGameEventListener(Ljava/util/function/BiConsumer;)V"
        )
    )
    private void bc$addMultipartsStart(Entity entity, CallbackInfo ci) {
        if (entity instanceof MultipartEntity multipart
            && entity.level() instanceof MultipartServerLevelState state) {
            for (MultipartEntityPart<?> part : multipart.getParts()) {
                state.bc$getMultipartEntities().put(part.getId(), part);
            }
        }
    }

    @Inject(
        method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;updateDynamicGameEventListener(Ljava/util/function/BiConsumer;)V"
        )
    )
    private void bc$removeMultipartsEnd(Entity entity, CallbackInfo ci) {
        if (entity instanceof MultipartEntity multipart
            && entity.level() instanceof MultipartServerLevelState state) {
            for (MultipartEntityPart<?> part : multipart.getParts()) {
                state.bc$getMultipartEntities().remove(part.getId());
            }
        }
    }
}
