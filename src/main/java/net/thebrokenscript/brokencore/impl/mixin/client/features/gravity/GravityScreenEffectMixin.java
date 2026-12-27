package net.thebrokenscript.brokencore.impl.mixin.client.features.gravity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
public abstract class GravityScreenEffectMixin {
    @SuppressWarnings("UnresolvedMixinReference") // Neoforge adds getOverlayBlock
    @WrapOperation(
        method = {"getViewBlockingState", "getOverlayBlock"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;set(DDD)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
        )
    )
    private static BlockPos.MutableBlockPos bc$rotateOverlaySample(
        BlockPos.MutableBlockPos instance, double x, double y, double z,
        Operation<BlockPos.MutableBlockPos> original,
        @Local(argsOnly = true) Player player
    ) {
        Vec3 offset = new Vec3(x - player.getX(), y - player.getEyeY(), z - player.getZ());
        Vec3 point = player.getEyePosition()
            .add(((EntityGravityExt) player).bc$toWorld(offset));

        return original.call(instance, point.x, point.y, point.z);
    }
}
