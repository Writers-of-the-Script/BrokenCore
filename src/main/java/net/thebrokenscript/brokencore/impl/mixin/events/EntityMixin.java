package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.EntityEvents;
import net.thebrokenscript.brokencore.api.event.game.LevelTickEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    public abstract Vec3 getPosition(float partialTicks);

    @Inject(method = "playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), cancellable = true)
    public void bc$tickLevelPost(CallbackInfo ci, @Local(argsOnly = true) SoundEvent event, @Local(argsOnly = true, ordinal = 0) float pitch, @Local(argsOnly = true, ordinal = 1) float volume) {
        final var ent = (Entity)(Object)this;

        if (GameEvent.callCancelable(EntityEvents.PLAY_SOUND, new EntityEvents.PlaySound(
            ent,
            ent.level(),
            event,
            ent.getSoundSource(),
            getPosition(0f),
            volume,
            pitch,
            ent.level().isClientSide
        ))) {
            ci.cancel();
        }
    }
}
