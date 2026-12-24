package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuConstructor
import net.minecraft.world.inventory.MenuType
import net.thebrokenscript.brokencore.api.registry.entries.CustomMenuType

/**
 * An extension of the [RegistryEntry] class for [AbstractContainerMenu] objects, adding various convenience methods.
 */
class MenuEntry<T : AbstractContainerMenu>(key: ResourceKey<MenuType<*>>) :
    RegistryEntry<MenuType<*>, CustomMenuType<T>>(key) {
    /**
     * Create the menu.
     */
    fun create(id: Int, inv: Inventory): T = get().create(id, inv)

    /**
     * Convert this into a [MenuConstructor] for use in-game.
     */
    fun asProvider(): MenuConstructor = MenuConstructor { id, inv, _ -> create(id, inv) }

    /**
     * Open the menu for a [ServerPlayer], setting its title to the [displayName] provided.
     */
    fun open(player: ServerPlayer, displayName: Component): Unit = run { open(player, displayName, asProvider()) }

    /**
     * Open a menu for a [ServerPlayer], setting its title to the [displayName] provided, and using a custom [MenuConstructor].
     */
    fun open(player: ServerPlayer, displayName: Component, provider: MenuConstructor): Unit = run {
        player.openMenu(SimpleMenuProvider(provider, displayName))
    }
}
