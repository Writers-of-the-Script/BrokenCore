@file:JvmName("PropertiesUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour

fun BlockBehaviour.Properties.noSound(): BlockBehaviour.Properties = sound(SoundType.EMPTY)
fun BlockBehaviour.Properties.nonConductive(): BlockBehaviour.Properties = isRedstoneConductor { _, _, _ -> false }
fun BlockBehaviour.Properties.postProcess(): BlockBehaviour.Properties = hasPostProcess { _, _, _ -> true }
fun BlockBehaviour.Properties.emissive(): BlockBehaviour.Properties = emissiveRendering { _, _, _ -> true }
fun BlockBehaviour.Properties.indestructible(): BlockBehaviour.Properties = strength(-1f, 3600000f)
fun BlockBehaviour.Properties.light(value: Int): BlockBehaviour.Properties = lightLevel { value }

fun Item.Properties.foodProps(block: FoodProperties.Builder.() -> Unit): Item.Properties =
    food(FoodProperties.Builder().apply(block).build())
