package net.thebrokenscript.brokencore.api.mixinterfaces

import net.minecraft.world.entity.Entity
import net.minecraft.world.level.entity.LevelEntityGetterAdapter

interface ServerLevelExt {
    @Suppress("FunctionName")
    fun brokencore_getEntities(): LevelEntityGetterAdapter<Entity>
}