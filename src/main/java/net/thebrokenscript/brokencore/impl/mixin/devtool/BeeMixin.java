package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Bee;
import net.thebrokenscript.brokencore.impl.debug.info.DebugBeeInfo;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MobDebugExt;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

@Mixin(Bee.class)
public abstract class BeeMixin implements DebugValueSource {
    @Shadow
    @Nullable
    public abstract BlockPos getHivePos();

    @Shadow
    @Nullable
    public abstract BlockPos getSavedFlowerPos();

    @Shadow
    public abstract int getTravellingTicks();

    @Shadow
    public abstract List<BlockPos> getBlacklistedHives();

    @Override
    public void bc$registerDebugValues(@NotNull ServerLevel level, @NotNull Registration registration) {
        ((MobDebugExt) this).bc$registerMobDebugValues(level, registration);

        registration.register(
            DebugSubscriptions.BEES, () -> new DebugBeeInfo(
                Optional.ofNullable(this.getHivePos()),
                Optional.ofNullable(this.getSavedFlowerPos()),
                this.getTravellingTicks(),
                this.getBlacklistedHives()
            )
        );
    }
}
