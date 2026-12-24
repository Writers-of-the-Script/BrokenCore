package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ChunkMapDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin implements ChunkMapDebugExt {
    @Shadow @Final ServerLevel level;

    @Shadow
    @Nullable
    protected abstract ChunkHolder getVisibleChunkIfPresent(long chunkPos);

    @Inject(
        method = "onChunkReadyToSend",
        at = @At("TAIL")
    )
    public void bc$debugRegisterChunk(LevelChunk chunk, CallbackInfo ci) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().registerChunk(chunk);
    }

    @Override
    public @Nullable ChunkStatus bc$getLatestStatus(final long key) {
        ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(key);

        return chunkHolder != null ? chunkHolder.getLatestStatus() : null;
    }
}
