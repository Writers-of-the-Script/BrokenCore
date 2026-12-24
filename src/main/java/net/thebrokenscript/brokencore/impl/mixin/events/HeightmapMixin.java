package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.WorldEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(Heightmap.class)
public class HeightmapMixin {


    @Shadow
    @Final
    private ChunkAccess chunk;

    @Inject(method = "primeHeightmaps", at = @At(value = "INVOKE", target = "Ljava/util/Set;iterator()Ljava/util/Iterator;"))
    private static void bc$callEvent(ChunkAccess chunk, Set<Heightmap.Types> types, CallbackInfo ci, @Local(ordinal = 2) int x, @Local(ordinal = 3) int z) {
        GameEvent.call(
            WorldEvents.HEIGHTMAP_PRIMING,
            new WorldEvents.HeightmapPriming(
                x, z, chunk
            )
        );
    }


}
