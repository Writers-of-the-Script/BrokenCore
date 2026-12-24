package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.LivingEntityEvents;
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(
        method = "tick",
        at = @At("HEAD")
    )
    public void bc$tickEventPre(CallbackInfo ci) {
        GameEvent.call(PlayerEvents.TICK_PRE, new PlayerEvents.PlayerData((Player) (Object) this));
    }

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    public void bc$tickEventPost(CallbackInfo ci) {
        GameEvent.call(PlayerEvents.TICK_POST, new PlayerEvents.PlayerData((Player) (Object) this));
    }

    @WrapOperation(
        method = "actuallyHurt",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"
        )
    )
    public float bc$preDamage(Player instance, DamageSource damageSource, float v, Operation<Float> original) {
        var orig = original.call(instance, damageSource, v);
        var event = new LivingEntityEvents.DamagePre(instance, damageSource, orig);

        GameEvent.callCancelable(LivingEntityEvents.DAMAGE_PRE, event);

        return event.getCanceled() ? 0f : event.getDamage();
    }

    @Inject(
        method = "actuallyHurt",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;gameEvent(Lnet/minecraft/core/Holder;)V",
            shift = At.Shift.AFTER
        )
    )
    public void bc$postDamage(DamageSource damageSource, float damageAmount, CallbackInfo ci) {
        GameEvent.call(
            LivingEntityEvents.DAMAGE_POST,
            new LivingEntityEvents.DamagePost((LivingEntity) (Object) this, damageSource, damageAmount)
        );
    }

    @Inject(
        method = "attack",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$fireAttackEvent(Entity target, CallbackInfo ci) {
        if (GameEvent.callCancelable(
            PlayerEvents.ATTACK_ENTITY,
            new PlayerEvents.AttackEntity((Player) (Object) this, target)
        )) {
            ci.cancel();
        }
    }
}
