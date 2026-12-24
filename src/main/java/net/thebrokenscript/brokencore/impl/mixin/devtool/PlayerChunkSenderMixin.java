package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerChunkSender.class)
public class PlayerChunkSenderMixin {
    @Inject(
        method = "sendChunk",
        at = @At("TAIL")
    )
    private static void bc$debugSendChunk(
        ServerGamePacketListenerImpl packetListener,
        ServerLevel level,
        LevelChunk chunk,
        CallbackInfo ci
    ) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().startTrackingChunk(packetListener.player, chunk.getPos());
    }
}
