package net.thebrokenscript.brokencore.impl.mixin.devtool.behaviors;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.npc.Villager;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerLevelDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(VillagerMakeLove.class)
public class VillagerMakeLoveMixin {
    @SuppressWarnings({ "OptionalUsedAsFieldOrParameterType", "OptionalGetWithoutIsPresent" })
    @Inject(
        method = "tryToGiveBirth",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/village/poi/PoiManager;release(Lnet/minecraft/core/BlockPos;)Z"
        )
    )
    private static void bc$debugUpdatePoi(
        ServerLevel level,
        Villager parent,
        Villager partner,
        CallbackInfo ci,
        @Local(ordinal = 0) Optional<BlockPos> childsBed
    ) {
        ((ServerLevelDebugExt) level).bc$debugSynchronizers().updatePoi(childsBed.get());
    }
}
