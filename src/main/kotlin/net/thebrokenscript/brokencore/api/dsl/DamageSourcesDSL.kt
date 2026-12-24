@file:JvmName("DamageSourcesUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageSources
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.impl.mixin.features.damage.DamageSourcesAccessor

@Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS", "TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
fun DamageSources.player(): DamageSource = playerAttack(null)

fun DamageSources.source(damageTypeKey: ResourceKey<DamageType>, entity: Entity?): DamageSource =
    (this as DamageSourcesAccessor).`bc$sourceWithCausing`(damageTypeKey, entity)

fun DamageSources.source(
    damageTypeKey: ResourceKey<DamageType>, causingEntity: Entity?, directEntity: Entity?
): DamageSource =
    (this as DamageSourcesAccessor).`bc$sourceWithCausingDirect`(damageTypeKey, causingEntity, directEntity)

