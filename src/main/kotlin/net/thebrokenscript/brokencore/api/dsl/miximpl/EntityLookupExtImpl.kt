package net.thebrokenscript.brokencore.api.dsl.miximpl

import it.unimi.dsi.fastutil.longs.Long2ObjectMap
import net.minecraft.world.level.entity.*
import net.thebrokenscript.brokencore.api.mixinterfaces.EntityLookupExt
import net.thebrokenscript.brokencore.impl.mixin.features.entitylookup.EntitySectionStorageAccessor
import net.thebrokenscript.brokencore.impl.mixin.features.entitylookup.LevelEntityGetterAdapterAccessor

@Suppress("UNCHECKED_CAST")
internal val <T : EntityAccess> EntityLookup<T>.ext: EntityLookupExt<T> get() = this as EntityLookupExt<T>

@Suppress("UNCHECKED_CAST")
internal val <T : EntityAccess> EntitySection<T>.ext: EntityLookupExt<T> get() = this as EntityLookupExt<T>

@Suppress("UNCHECKED_CAST")
internal val <T : EntityAccess> EntitySectionStorage<T>.sections: Long2ObjectMap<EntitySection<T>> get() = (this as EntitySectionStorageAccessor<T>).`bc$getSections`()

@Suppress("UNCHECKED_CAST")
internal val <T : EntityAccess> LevelEntityGetterAdapter<T>.acc: LevelEntityGetterAdapterAccessor<T> get() = this as LevelEntityGetterAdapterAccessor<T>

fun <T : EntityAccess, U : T> EntityLookup<T>.byClass(clazz: Class<U>): Collection<U> = ext.`bc$getByClass`(clazz)
inline fun <T : EntityAccess, reified U : T> EntityLookup<T>.byClass(): Collection<U> = byClass(U::class.java)
operator fun <T : EntityAccess, U : T> EntityLookup<T>.get(clazz: Class<U>): Collection<U> = byClass(clazz)

fun <T : EntityAccess, U : T> EntitySection<T>.byClass(clazz: Class<U>): Collection<U> = ext.`bc$getByClass`(clazz)
inline fun <T : EntityAccess, reified U : T> EntitySection<T>.byClass(): Collection<U> = byClass(U::class.java)
operator fun <T : EntityAccess, U : T> EntitySection<T>.get(clazz: Class<U>): Collection<U> = byClass(clazz)

fun <T : EntityAccess, U : T> EntitySectionStorage<T>.byClass(clazz: Class<U>): Collection<U> =
    sections.flatMap { it.value.byClass(clazz) }

inline fun <T : EntityAccess, reified U : T> EntitySectionStorage<T>.byClass(): Collection<U> = byClass(U::class.java)
operator fun <T : EntityAccess, U : T> EntitySectionStorage<T>.get(clazz: Class<U>): Collection<U> = byClass(clazz)

fun <T : EntityAccess, U : T> LevelEntityGetterAdapter<T>.byClass(clazz: Class<U>): Collection<U> =
    (acc.`bc$getVisibleEntities`().byClass(clazz) + acc.`bc$getSectionStorage`().byClass(clazz)).distinctBy { it.uuid }

inline fun <T : EntityAccess, reified U : T> LevelEntityGetterAdapter<T>.byClass(): Collection<U> =
    byClass(U::class.java)

operator fun <T : EntityAccess, U : T> LevelEntityGetterAdapter<T>.get(clazz: Class<U>): Collection<U> = byClass(clazz)
