package net.thebrokenscript.brokencore.impl.mixin.events;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.LivingEntityEvents;
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player {
    public ServerPlayerMixin(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
        super(level, pos, yRot, gameProfile);
    }

    @Shadow
    public abstract ServerLevel serverLevel();

    @Inject(
        method = "changeDimension",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$changeDimension(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        if (isRemoved()) return;

        if (serverLevel().dimension() != transition.newLevel().dimension()) {
            if (GameEvent.callCancelable(
                PlayerEvents.CHANGE_DIMENSION,
                new PlayerEvents.ChangeDimension(
                    (ServerPlayer) (Object) this,
                    serverLevel().dimension(),
                    transition.newLevel().dimension()
                )
            )) {
                cir.setReturnValue(null);
            }
        }
    }

    @Inject(
        method = "startSleeping",
        at = @At("TAIL"),
        cancellable = true
    )
    private void canSleep(BlockPos pos, CallbackInfo ci) {
        boolean canceled = GameEvent.callCancelable(
            PlayerEvents.SLEEP,
            new PlayerEvents.Sleep((ServerPlayer) (Object) this)
        );

        if (canceled) {
            stopSleepInBed(true, true);
            ci.cancel();
        }
    }

    @Inject(
        method = "restoreFrom",
        at = @At("TAIL")
    )
    public void bc$cloneEvent(ServerPlayer that, boolean keepEverything, CallbackInfo ci) {
        GameEvent.call(PlayerEvents.CLONE, new PlayerEvents.Clone((ServerPlayer) (Object) this, that, !keepEverything));
    }

    @Inject(
        method = "die",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$deathEvent(DamageSource damageSource, CallbackInfo ci) {
        if (GameEvent.callCancelable(
            LivingEntityEvents.DEATH,
            new LivingEntityEvents.Death(this, damageSource)
        )) ci.cancel();
    }
}
