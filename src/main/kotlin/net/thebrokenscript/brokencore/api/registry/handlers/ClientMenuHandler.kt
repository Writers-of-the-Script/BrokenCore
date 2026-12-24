package net.thebrokenscript.brokencore.api.registry.handlers

import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.ScreenFactory

object ClientMenuHandler {
    private val screens = linkedMapOf<String, ScreenInfo<*, *>>()
    private var consumer: Consumer? = null

    @JvmStatic
    @Synchronized
    fun add(id: String, info: ScreenInfo<*, *>) {
        val cons = consumer
        if (cons != null) info.push(cons) else screens[id] = info
    }

    @JvmOverloads
    @Synchronized
    fun pushScreens(cons: Consumer, live: Boolean = true) {
        screens.values.forEach { it.push(cons) }
        screens.clear()
        consumer = if (live) cons else null
    }

    /**
     * Information for registering a screen.
     *
     * This only exists because Kotlin's generics are way too strict (which, honestly,
     * is a good thing), otherwise I'd just use pairs.
     */
    class ScreenInfo<M : AbstractContainerMenu, S>(
        private val menuType: () -> MenuType<M>, private val screen: ScreenFactory<M, S>
    ) where S : Screen, S : MenuAccess<M> {
        fun push(cons: Consumer) = cons.registerScreen(menuType, screen)
    }

    /**
     * A consumer for registering things for the [ClientMenuHandler].
     */
    interface Consumer {
        /**
         * Register a screen for a menu type.
         */
        fun <M : AbstractContainerMenu, S> registerScreen(
            menuType: () -> MenuType<M>, screen: ScreenFactory<M, S>
        ) where S : Screen, S : MenuAccess<M>
    }
}