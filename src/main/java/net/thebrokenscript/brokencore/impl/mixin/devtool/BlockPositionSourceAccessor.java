package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockPositionSource.class)
public interface BlockPositionSourceAccessor {
    @Accessor("pos")
    BlockPos bc$pos();
}
