package net.thebrokenscript.brokencore.impl.debug.util.brain

import net.minecraft.world.entity.ai.memory.MemoryModuleType

interface BrainVisitor {
    fun <U> acceptEmpty(type: MemoryModuleType<U>)
    fun <U> accept(type: MemoryModuleType<U>, value: U)
    fun <U> accept(type: MemoryModuleType<U>, value: U, timeToLive: Long)
}