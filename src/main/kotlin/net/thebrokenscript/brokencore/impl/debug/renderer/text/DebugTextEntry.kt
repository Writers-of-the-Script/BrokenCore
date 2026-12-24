package net.thebrokenscript.brokencore.impl.debug.renderer.text

import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.impl.debug.config.DebugTextOption

class DebugTextEntry<E : Entity, T>(
    val parent: TextDebugger<E, T>,
    val option: DebugTextOption,
    val color: (E, T, String) -> Int,
    val scale: Float,
    val getter: (E, T) -> Iterable<String>?
) {
    val enabledForAll get() = option.status.all
    val enabledForSelected get() = option.status.selected
}