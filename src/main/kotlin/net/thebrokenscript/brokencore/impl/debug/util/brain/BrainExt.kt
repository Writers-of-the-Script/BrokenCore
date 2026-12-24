package net.thebrokenscript.brokencore.impl.debug.util.brain

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.memory.ExpirableValue
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import java.util.*
import kotlin.jvm.optionals.getOrNull

@Suppress("DEPRECATION")
fun <E : LivingEntity> Brain<E>.forEach(visitor: BrainVisitor) {
    memories.forEach { (type, slot) ->
        callVisitor(visitor, type, slot)
    }
}

@Suppress("UNCHECKED_CAST")
private fun <U> callVisitor(
    visitor: BrainVisitor, type: MemoryModuleType<U>, slot: Optional<out ExpirableValue<*>>
) {
    val value = slot.getOrNull()

    if (value != null) {
        if (value.canExpire()) {
            visitor.accept(type, value.value as U, value.timeToLive)
        } else {
            visitor.accept(type, value.value as U)
        }
    } else {
        visitor.acceptEmpty(type)
    }
}

