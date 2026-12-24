package net.thebrokenscript.brokencore.api.registry.builders.interfaces

import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType

/**
 * A better menu constructor as a functional interface.
 */
// how the fuck it let me have two methods in a single functional interface is beyond me.
fun interface SimpleMenuConstructor<M : AbstractContainerMenu> {
    /**
     * Create the menu.
     */
    fun create(type: MenuType<M>?, containerId: Int, playerInv: Inventory): M

    /**
     * Create the menu without a [MenuType] instance.
     */
    fun createNoType(containerId: Int, playerInv: Inventory) = create(null, containerId, playerInv)
}
