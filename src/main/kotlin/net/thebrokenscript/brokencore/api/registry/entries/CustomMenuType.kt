package net.thebrokenscript.brokencore.api.registry.entries

import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.MenuConstructor

/**
 * Literally just an inherited version of [MenuType] for our menu constructors to make Minecraft (the game) happy.
 */
class CustomMenuType<T : AbstractContainerMenu>(
    private val ctor: MenuConstructor<T>, requiredFeatures: FeatureFlagSet
) : MenuType<T>(ctor::createNoType, requiredFeatures) {
    override fun create(containerId: Int, playerInventory: Inventory): T {
        return ctor.create(this, containerId, playerInventory)
    }
}
