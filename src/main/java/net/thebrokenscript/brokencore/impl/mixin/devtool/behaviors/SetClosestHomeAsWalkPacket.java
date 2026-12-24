package net.thebrokenscript.brokencore.impl.mixin.devtool.behaviors;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Predicate;

@Mixin(AcquirePoi.class)
public class SetClosestHomeAsWalkPacket {
    @Inject(
        method = "lambda$create$4",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/behavior/declarative/MemoryAccessor;set(Ljava/lang/Object;)V"
        )
    )
    private static void bc$debugUpdatePoi(
        PoiManager poimanager,
        Predicate acquirablePois,
        BlockPos blockpos,
        MemoryAccessor p_258300_,
        ServerLevel level,
        Optional entityEventId,
        PathfinderMob p_258293_,
        Long2ObjectMap long2objectmap,
        Holder p_340720_,
        CallbackInfo ci
    ) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().updatePoi(blockpos);
    }
}
