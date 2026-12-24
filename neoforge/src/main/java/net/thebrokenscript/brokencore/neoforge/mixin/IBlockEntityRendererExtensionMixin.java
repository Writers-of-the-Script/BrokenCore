package net.thebrokenscript.brokencore.neoforge.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension;
import net.thebrokenscript.brokencore.api.blocks.CustomRenderBounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IBlockEntityRendererExtension.class)
public interface IBlockEntityRendererExtensionMixin {

    @ModifyReturnValue(
        method = "getRenderBoundingBox(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/world/phys/AABB;",
        at = @At("RETURN"),
        remap = false
    )
    private AABB bc$customRenderBounds(AABB original, BlockEntity blockEntity) {
        return this instanceof CustomRenderBounds bounds ? bounds.bcRenderBounds(blockEntity) : original;
    }
}
