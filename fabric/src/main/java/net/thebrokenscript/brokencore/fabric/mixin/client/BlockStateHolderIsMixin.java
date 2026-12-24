package net.thebrokenscript.brokencore.fabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateHolderIsMixin {
    @Shadow public abstract Block getBlock();

    @ModifyReturnValue(method = "is(Lnet/minecraft/core/Holder;)Z", at = @At("RETURN"))
    private boolean bc$compareEntryValue(boolean original, Holder<Block> holder) {
        return original || (holder instanceof RegistryEntry<?, ?> && holder.isBound() && getBlock() == holder.value());
    }
}
