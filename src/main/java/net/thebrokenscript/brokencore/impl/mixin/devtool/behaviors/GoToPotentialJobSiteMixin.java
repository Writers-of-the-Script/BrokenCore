package net.thebrokenscript.brokencore.impl.mixin.devtool.behaviors;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.GoToPotentialJobSite;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GoToPotentialJobSite.class)
public class GoToPotentialJobSiteMixin {
    @Inject(
        method = "lambda$stop$2",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/DebugPackets;sendPoiTicketCountPacket(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V"
        )
    )
    private static void bc$debugUpdatePoi(ServerLevel level, GlobalPos pos, CallbackInfo ci) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().updatePoi(pos.pos());
    }
}
