package net.thebrokenscript.brokencore.impl.mixin.features.multipart;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntityPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(
        method = "attack",
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/player/Player;setLastHurtMob(Lnet/minecraft/world/entity/Entity;)V"
            )
        ),
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;level()Lnet/minecraft/world/level/Level;",
            ordinal = 0
        )
    )
    public void bc$fixMultiparts(Entity target, CallbackInfo ci, @Local(ordinal = 1) LocalRef<Entity> entity) {
        if (entity.get() instanceof MultipartEntityPart<?> part) {
            entity.set(part.getParent());
        }
    }
}
