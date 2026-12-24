@file:JvmName("ItemUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.phys.Vec3

fun LevelAccessor.tryDropItems(pos: Vec3, stack: ItemStack, pickUpDelay: Int = 10) {
    if (this !is ServerLevel) return

    val ent = ItemEntity(this, pos.x, pos.y, pos.z, stack)

    ent.setPickUpDelay(pickUpDelay)
    addFreshEntity(ent)
}
