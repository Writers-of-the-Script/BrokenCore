package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.LivingEntityEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @WrapOperation(
        method = "checkTotemDeathProtection",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"
        )
    )
    public boolean bc$injectUseTotemEvent(
        ItemStack instance,
        Item item,
        Operation<Boolean> original,
        @Local(argsOnly = true) DamageSource damageSource,
        @Local InteractionHand hand
    ) {
        if (!original.call(instance, item)) return false;

        return !GameEvent.callCancelable(
            LivingEntityEvents.USE_TOTEM,
            new LivingEntityEvents.UseTotem((LivingEntity) (Object) this, damageSource, instance, hand)
        );
    }

    @WrapOperation(
        method = "actuallyHurt",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"
        )
    )
    public float bc$preDamage(
        LivingEntity instance,
        DamageSource damageSource,
        float damageAmount,
        Operation<Float> original
    ) {
        var orig = original.call(instance, damageSource, damageAmount);
        var event = new LivingEntityEvents.DamagePre(instance, damageSource, orig);

        GameEvent.callCancelable(LivingEntityEvents.DAMAGE_PRE, event);

        return event.getCanceled() ? 0f : event.getDamage();
    }

    @Inject(
        method = "actuallyHurt",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;gameEvent(Lnet/minecraft/core/Holder;)V",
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
        method = "die",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$deathEvent(DamageSource damageSource, CallbackInfo ci) {
        if (GameEvent.callCancelable(
            LivingEntityEvents.DEATH,
            new LivingEntityEvents.Death((LivingEntity) (Object) this, damageSource)
        )) ci.cancel();
    }

    @WrapMethod(method = "knockback")
    public void bc$knockbackEvent(double strength, double x, double z, Operation<Void> original) {
        var event = new LivingEntityEvents.Knockback((LivingEntity) (Object) this, strength, x, z);

        if (GameEvent.callCancelable(LivingEntityEvents.KNOCKBACK, event)) return;

        strength = event.getStrength();
        x = event.getX();
        z = event.getZ();

        original.call(strength, x, z);
    }
}
