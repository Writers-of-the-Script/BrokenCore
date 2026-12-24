package net.thebrokenscript.brokencore.impl.mixin.devtool.behaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.YieldJobSite;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.npc.Villager;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(YieldJobSite.class)
public class YieldJobSiteMixin {
    @Inject(
        method = "lambda$create$3",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/DebugPackets;sendPoiTicketCountPacket(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V"
        )
    )
    private static void bc$debugUpdatePoi(
        MemoryAccessor p_258904_,
        MemoryAccessor p_258905_,
        MemoryAccessor p_258901_,
        BlockPos blockpos,
        float speedModifier,
        ServerLevel level,
        Villager villager,
        CallbackInfo ci
    ) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().updatePoi(blockpos);
    }
}
