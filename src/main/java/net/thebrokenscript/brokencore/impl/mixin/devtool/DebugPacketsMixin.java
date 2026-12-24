package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugPackets.class)
public abstract class DebugPacketsMixin {
    @Inject(method = "sendPoiRemovedPacket", at = @At("HEAD"))
    private static void bc$poiRemoved(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().dropPoi(pos);
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "sendPoiAddedPacket", at = @At("HEAD"))
    private static void bc$poiAdded(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        ((SectionStorageAccessor<PoiSection>) level.getPoiManager()).bc$getOrLoad(SectionPos.asLong(pos))
            .flatMap(section -> ((PoiSectionAccessor) section).bc$getPoiRecord(pos))
            .ifPresent(record -> ((ServerLevelDebugExt) level).bc$debugSynchronizers().registerPoi(record));
    }

    @Inject(method = "sendPoiTicketCountPacket", at = @At("HEAD"))
    private static void bc$debugUpdatePoi(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().updatePoi(pos);
    }
}