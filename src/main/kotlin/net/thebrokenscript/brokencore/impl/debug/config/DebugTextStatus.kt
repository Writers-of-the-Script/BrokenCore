package net.thebrokenscript.brokencore.impl.debug.config

enum class DebugTextStatus(val all: Boolean, val selected: Boolean) {
    OFF(false, false),
    SHOW_FOR_SELECTED(false, true),
    SHOW_FOR_ALL(true, true);
}
