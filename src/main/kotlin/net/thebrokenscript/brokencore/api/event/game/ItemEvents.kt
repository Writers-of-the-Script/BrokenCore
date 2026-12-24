package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.item.ItemStack
import net.thebrokenscript.brokencore.api.event.GameEvent

object ItemEvents {
    @JvmField
    val MODIFY_ATTRIBUTES = GameEvent<ModifyAttributes>()

    open class ModifyAttributes(
        val stack: ItemStack,
        val removeModifier: (Holder<Attribute>, ResourceLocation) -> Unit,
        val addModifier: (Holder<Attribute>, AttributeModifier, EquipmentSlotGroup) -> Unit
    )
}