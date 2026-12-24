package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.thebrokenscript.brokencore.impl.debug.info.DebugHiveInfo;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BeehiveBlockEntity.class)
public class BeehiveBlockEntityMixin implements DebugValueSource {
    @Override
    public void bc$registerDebugValues(final @NotNull ServerLevel level, final Registration registration) {
        registration.register(
            DebugSubscriptions.BEE_HIVES,
            () -> DebugHiveInfo.pack((BeehiveBlockEntity) (Object) this)
        );
    }
}
