package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.debug.sync.LevelDebugSynchronizers;
import net.thebrokenscript.brokencore.impl.mixinterfaces.LevelBlockEntityCallbacks;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.CollectingNeighborUpdaterDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftServerDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin extends Level implements LevelBlockEntityCallbacks, ServerLevelDebugExt {
    @Shadow @Final private MinecraftServer server;

    @Unique private LevelDebugSynchronizers bc$debugSynchronizers;

    protected ServerLevelMixin(
        WritableLevelData levelData,
        ResourceKey<Level> dimension,
        RegistryAccess registryAccess,
        Holder<DimensionType> dimensionTypeRegistration,
        Supplier<ProfilerFiller> profiler,
        boolean isClientSide,
        boolean isDebug,
        long biomeZoomSeed,
        int maxChainedNeighborUpdates
    ) {
        super(
            levelData,
            dimension,
            registryAccess,
            dimensionTypeRegistration,
            profiler,
            isClientSide,
            isDebug,
            biomeZoomSeed,
            maxChainedNeighborUpdates
        );
    }

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$setupSynchronizers(
        MinecraftServer server,
        Executor dispatcher,
        LevelStorageSource.LevelStorageAccess levelStorageAccess,
        ServerLevelData serverLevelData,
        ResourceKey<Level> dimension,
        LevelStem levelStem,
        ChunkProgressListener progressListener,
        boolean isDebug,
        long biomeZoomSeed,
        List<CustomSpawner> customSpawners,
        boolean tickTime,
        RandomSequences randomSequences,
        CallbackInfo ci
    ) {
        bc$debugSynchronizers = new LevelDebugSynchronizers((ServerLevel) (Object) this);
    }

    @Inject(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;tick()V"
        )
    )
    public void bc$tickSynchronizers(BooleanSupplier hasTimeLeft, CallbackInfo ci, @Local ProfilerFiller profiler) {
        profiler.pop();
        profiler.push("debugSynchronizers");

        if (this.bc$debugSynchronizers.hasAnySubscriberFor(DebugSubscriptions.NEIGHBOR_UPDATES)) {
            ((CollectingNeighborUpdaterDebugExt) this.neighborUpdater).bc$setDebugListener(blockPos -> this.bc$debugSynchronizers.broadcastEventToTracking(blockPos,
                DebugSubscriptions.NEIGHBOR_UPDATES,
                blockPos
            ));
        } else {
            ((CollectingNeighborUpdaterDebugExt) this.neighborUpdater).bc$setDebugListener(null);
        }

        this.bc$debugSynchronizers.tick(((MinecraftServerDebugExt) this.server).bc$debugSubscribers());
    }

    @Inject(
        method = "unload",
        at = @At("TAIL")
    )
    public void bc$debugUnloadChunk(LevelChunk chunk, CallbackInfo ci) {
        this.bc$debugSynchronizers.dropChunk(chunk.getPos());
    }

    @Override
    public void bc$onBlockEntityAdded(BlockEntity blockEntity) {
        this.bc$debugSynchronizers.registerBlockEntity(blockEntity);
    }

    @Override
    public LevelDebugSynchronizers bc$debugSynchronizers() {
        return this.bc$debugSynchronizers;
    }
}
