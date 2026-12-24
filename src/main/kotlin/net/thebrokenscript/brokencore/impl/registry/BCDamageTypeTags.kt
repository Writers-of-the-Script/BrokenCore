package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.thebrokenscript.brokencore.impl.BrokenCore

object BCDamageTypeTags {
    val BYPASSES_TOTEM: TagKey<DamageType?> = create("bypasses_totem")

    @Suppress("SameParameterValue")
    private fun create(name: String): TagKey<DamageType?> {
        return TagKey.create(Registries.DAMAGE_TYPE, BrokenCore.id(name))
    }
}