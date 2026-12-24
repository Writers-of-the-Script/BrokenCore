package net.thebrokenscript.brokencore.api.queue

import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import java.util.*

open class EntityLocalQueue<E : Entity, L : Level>(
    protected val entityClass: Class<E>,
    protected val uuid: UUID,
    protected val level: L,
) {
    class Task<E : Entity> {}
}
