package net.thebrokenscript.brokencore.api.registry.builders.interfaces

import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

/**
 * An alternative screen factory for better generics.
 */
@SideOnly(Side.CLIENT)
fun interface ScreenFactory<M : AbstractContainerMenu, S> where S : Screen, S : MenuAccess<M> {
    /**
     * Create the menu.
     */
    fun create(menu: M, inventory: Inventory, displayName: Component): S
}
