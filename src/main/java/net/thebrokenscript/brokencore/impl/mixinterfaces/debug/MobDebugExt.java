package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.minecraft.server.level.ServerLevel;
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource;
import org.jetbrains.annotations.NotNull;

public interface MobDebugExt {
    void bc$registerMobDebugValues(final @NotNull ServerLevel level, final DebugValueSource.Registration registration);
}
