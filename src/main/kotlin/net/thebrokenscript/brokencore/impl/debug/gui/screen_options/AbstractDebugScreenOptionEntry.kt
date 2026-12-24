package net.thebrokenscript.brokencore.impl.debug.gui.screen_options

import net.minecraft.client.gui.components.ContainerObjectSelectionList

abstract class AbstractDebugScreenOptionEntry : ContainerObjectSelectionList.Entry<AbstractDebugScreenOptionEntry>() {
    abstract fun refreshEntry()
}