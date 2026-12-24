package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugFact;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface LevelRendererDebugExt {
    void bc$betterSectionStatistics(final BiConsumer<String, Consumer<DebugFact>> addFact);
}
