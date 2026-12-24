package net.thebrokenscript.brokencore.api.registry.util

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.thebrokenscript.brokencore.api.dsl.void
import net.thebrokenscript.brokencore.impl.mixin.features.loot.LootTableBuilderAccessor
import kotlin.jvm.optionals.getOrNull

fun LootTable.Builder.pool(builder: LootPool.Builder.() -> Unit): LootTable.Builder =
    withPool(LootPool.lootPool().apply(builder))

var LootTable.Builder.paramSet: LootContextParamSet?
    get() = (this as LootTableBuilderAccessor).`bc$getParamSet`()
    set(value) = value?.let { setParamSet(it) }.void()

var LootTable.Builder.randomSequence: ResourceLocation?
    get() = (this as LootTableBuilderAccessor).`bc$getRandomSequence`()?.getOrNull()
    set(value) = value?.let { setRandomSequence(it) }.void()

var LootPool.Builder.rolls: Float
    get() = 0f
    set(value) = setRolls(ConstantValue.exactly(value)).void()

var LootPool.Builder.bonusRolls: Float
    get() = 0f
    set(value) = setBonusRolls(ConstantValue.exactly(value)).void()

fun <T : LootItemCondition.Builder> LootPool.Builder.condition(cond: T, block: T.() -> Unit = {}): LootPool.Builder =
    `when`(cond.apply(block))

fun <T : LootPoolEntryContainer.Builder<out T>> LootPool.Builder.entry(
    cond: T, block: T.() -> Unit = {}
): LootPool.Builder = add(cond.apply(block))
