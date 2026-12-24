package net.thebrokenscript.brokencore.impl.mixin.features.level;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.thebrokenscript.brokencore.impl.mixinterfaces.LevelBlockEntityCallbacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelChunk.class)
public class LevelChunkMixin {
    @WrapOperation(
        method = "addAndRegisterBlockEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/LevelChunk;updateBlockEntityTicker(Lnet/minecraft/world/level/block/entity/BlockEntity;)V"
        )
    )
    public void bc$blockEntityCallbacks(LevelChunk instance, BlockEntity blockEntity, Operation<Void> original) {
        if (instance.getLevel() instanceof LevelBlockEntityCallbacks cb) {
            cb.bc$onBlockEntityAdded(blockEntity);
        }

        original.call(instance, blockEntity);
    }
}
