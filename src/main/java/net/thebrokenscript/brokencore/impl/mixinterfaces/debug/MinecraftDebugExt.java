package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.thebrokenscript.brokencore.impl.debug.config.DebugOptionEntryList;
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntryList;
import org.jetbrains.annotations.Nullable;

public interface MinecraftDebugExt {
    @Nullable
    DebugScreenEntryList bc$debugEntries();

    @Nullable
    DebugOptionEntryList bc$debugOptions();
}
