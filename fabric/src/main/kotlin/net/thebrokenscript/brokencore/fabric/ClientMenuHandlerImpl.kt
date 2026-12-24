package net.thebrokenscript.brokencore.fabric

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.ScreenFactory
import net.thebrokenscript.brokencore.api.registry.handlers.ClientMenuHandler

@Environment(EnvType.CLIENT)
object ClientMenuHandlerImpl : ClientMenuHandler.Consumer {
    override fun <M : AbstractContainerMenu, S> registerScreen(
        menuType: () -> MenuType<M>, screen: ScreenFactory<M, S>
    ) where S : Screen, S : MenuAccess<M> {
        MenuScreens.register(menuType(), screen::create)
    }
}