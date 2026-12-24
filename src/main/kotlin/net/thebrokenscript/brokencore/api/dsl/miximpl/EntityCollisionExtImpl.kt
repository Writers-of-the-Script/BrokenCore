package net.thebrokenscript.brokencore.api.dsl.miximpl

import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.mixinterfaces.EntityCollisionExt

var Entity.isCollidable
    get() = (this as EntityCollisionExt).`bc$isCollidable`
    set(value) {
        (this as EntityCollisionExt).`bc$isCollidable` = value
    }
