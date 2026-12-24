package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.mojang.datafixers.DataFixer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.thebrokenscript.brokencore.impl.debug.data.ChunkLoadStatusView;
import net.thebrokenscript.brokencore.impl.debug.subscribers.ServerDebugSubscribers;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ChunkMapDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftServerDebugExt;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.Proxy;
import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin implements MinecraftServerDebugExt {
    @Shadow private ProfilerFiller profiler;
    @Unique private ServerDebugSubscribers bc$debugSubscribers;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$setupDebugSubs(
        Thread serverThread,
        LevelStorageSource.LevelStorageAccess storageSource,
        PackRepository packRepository,
        WorldStem worldStem,
        Proxy proxy,
        DataFixer fixerUpper,
        Services services,
        ChunkProgressListenerFactory progressListenerFactory,
        CallbackInfo ci
    ) {
        bc$debugSubscribers = new ServerDebugSubscribers((MinecraftServer) (Object) this);
    }

    @Inject(
        method = "tickChildren",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;tick()V"
        )
    )
    public void bc$tickDebugSubs(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        profiler.popPush("debugSubscribers");
        this.bc$debugSubscribers.tick();
    }

    @Override
    public ServerDebugSubscribers bc$debugSubscribers() {
        return this.bc$debugSubscribers;
    }

    @Override
    public ChunkLoadStatusView bc$createChunkLoadStatusView(final int radius) {
        MinecraftServer me = (MinecraftServer) (Object) this;

        return new ChunkLoadStatusView() {
            private @Nullable ChunkMap chunkMap;
            private int centerChunkX;
            private int centerChunkZ;

            @Override
            public void moveTo(final @NonNull ResourceKey<Level> dimension, final @NonNull ChunkPos centerChunk) {
                ServerLevel level = me.getLevel(dimension);
                chunkMap = level != null ? level.getChunkSource().chunkMap : null;
                centerChunkX = centerChunk.x;
                centerChunkZ = centerChunk.z;
            }

            @Override
            public @Nullable ChunkStatus get(final int x, final int z) {
                return chunkMap == null ?
                       null :
                       ((ChunkMapDebugExt) chunkMap).bc$getLatestStatus(ChunkPos.asLong(
                           x + centerChunkX - radius,
                           z + centerChunkZ - radius
                       ));
            }

            @Override
            public int radius() {
                return radius;
            }
        };
    }
}
