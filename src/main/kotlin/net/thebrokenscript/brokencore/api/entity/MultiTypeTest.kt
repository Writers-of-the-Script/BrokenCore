package net.thebrokenscript.brokencore.api.entity

import net.minecraft.world.entity.Entity
import net.minecraft.world.level.entity.EntityTypeTest
import kotlin.jvm.javaClass

 object MultiTypeTest {
    fun forClasses(vararg types: Class<out Entity>): EntityTypeTest<Entity, Entity> {
        return object : EntityTypeTest<Entity, Entity> {
            override fun tryCast(it: Entity): Entity? =
                if (types.any { type -> type.isAssignableFrom(it.javaClass) }) it else null

            override fun getBaseClass() = Entity::class.java
        }
    }
}
