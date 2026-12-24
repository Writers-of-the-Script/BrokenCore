package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.impl.debug.sync.LevelDebugSynchronizers;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(ChunkMap.TrackedEntity.class)
public class TrackedEntityVanillaMixin {
    @Shadow @Final private Set<ServerPlayerConnection> seenBy;
    @Shadow @Final Entity entity;

    @Unique
    private @Nullable LevelDebugSynchronizers bc$syncs() {
        return this.entity.level() instanceof ServerLevelDebugExt level ? level.bc$debugSynchronizers() : null;
    }

    @Inject(
        method = "updatePlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerEntity;addPairing(Lnet/minecraft/server/level/ServerPlayer;)V"
        )
    )
    private void bc$debugAddPairing(ServerPlayer player, CallbackInfo ci) {
        LevelDebugSynchronizers syncs = bc$syncs();
        if (syncs == null) return;

        if (this.seenBy.size() == 1) {
            syncs.registerEntity(this.entity);
        }
        syncs.startTrackingEntity(player, this.entity);
    }
}