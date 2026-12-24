package net.thebrokenscript.brokencore.impl.mixin.features.targetsync;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.thebrokenscript.brokencore.api.mixinterfaces.ClientTargetAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

@Mixin(Mob.class)
public class MobMixin implements ClientTargetAccess {
    @Unique
    private static final EntityDataAccessor<Optional<UUID>> CLIENT_TARGET_ID =
            SynchedEntityData.defineId(Mob.class, EntityDataSerializers.OPTIONAL_UUID);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void addTargetSync(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(CLIENT_TARGET_ID, Optional.empty());
    }

    @Inject(method = "setTarget", at = @At("TAIL"))
    private void syncTargetToClient(@Nullable LivingEntity target, CallbackInfo ci) {
        Mob mob = (Mob)(Object)this;
        Level level = mob.level();
        if (level != null && !level.isClientSide) {
            mob.getEntityData().set(CLIENT_TARGET_ID,
                    Optional.ofNullable(target != null ? target.getUUID() : null));
        }
    }

    @Unique
    public UUID bc$getClientTargetUUID() {
        return ((Mob)(Object)this).getEntityData().get(CLIENT_TARGET_ID).orElse(null);
    }
}
