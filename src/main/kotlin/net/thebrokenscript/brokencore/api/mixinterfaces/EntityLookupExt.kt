package net.thebrokenscript.brokencore.api.mixinterfaces

import net.minecraft.world.level.entity.EntityAccess

interface EntityLookupExt<T : EntityAccess> {
    @Suppress("FunctionName") // mixin
    fun <U : T> `bc$getByClass`(clazz: Class<U>): Collection<U>
}
