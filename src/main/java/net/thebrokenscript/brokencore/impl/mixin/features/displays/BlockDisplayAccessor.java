package net.thebrokenscript.brokencore.impl.mixin.features.displays;

import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.BlockDisplay.class)
public interface BlockDisplayAccessor {
    @Invoker("getBlockState")
    BlockState bc$getBlockState();

    @Invoker("setBlockState")
    void bc$setBlockState(BlockState blockState);
}
