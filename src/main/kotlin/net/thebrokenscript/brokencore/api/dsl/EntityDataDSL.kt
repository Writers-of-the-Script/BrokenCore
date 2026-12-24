@file:JvmName("EntityDataUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.network.syncher.EntityDataAccessor
import net.thebrokenscript.brokencore.api.entity.base.BaseMonster
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

class PersistentDataDelegate<T>(
    private val name: String?,
    private val getter: (String) -> T,
    private val setter: (String, T) -> Unit,
) : ReadWriteProperty<BaseMonster, T> {
    override fun getValue(thisRef: BaseMonster, property: KProperty<*>): T {
        return getter(name ?: property.name)
    }

    override fun setValue(thisRef: BaseMonster, property: KProperty<*>, value: T) {
        setter(name ?: property.name, value)
    }
}

class EntityDataDelegate<T>(private val acc: EntityDataAccessor<T>) : ReadWriteProperty<BaseMonster, T> {
    override fun getValue(thisRef: BaseMonster, property: KProperty<*>): T = thisRef.entityData.get(acc)

    @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS", "TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
    override fun setValue(thisRef: BaseMonster, property: KProperty<*>, value: T) = thisRef.entityData.set(acc, value)
}
