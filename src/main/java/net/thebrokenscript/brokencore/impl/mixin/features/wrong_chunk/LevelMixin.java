package net.thebrokenscript.brokencore.impl.mixin.features.wrong_chunk;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.thebrokenscript.brokencore.api.util.WrongChunkGetter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class LevelMixin {
    @Inject(
        method = "getChunkSource()Lnet/minecraft/server/level/ServerChunkCache;",
        at = @At("HEAD"),
        cancellable = true)
    public void bc$getWrongDimensionChunk(CallbackInfoReturnable<ServerChunkCache> cir) {
//        final var self = ((ServerLevel)(Object)this);
//        final var level = self.getServer().getLevel(Level.NETHER);
//        if (level != null) {
//            cir.setReturnValue(level.getChunkSource());
//        }
    }
}
