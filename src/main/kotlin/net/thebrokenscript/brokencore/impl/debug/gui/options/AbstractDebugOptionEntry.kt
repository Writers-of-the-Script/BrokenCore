package net.thebrokenscript.brokencore.impl.debug.gui.options

import net.minecraft.client.gui.components.ContainerObjectSelectionList

abstract class AbstractDebugOptionEntry : ContainerObjectSelectionList.Entry<AbstractDebugOptionEntry>() {
    abstract fun refreshEntry()
}