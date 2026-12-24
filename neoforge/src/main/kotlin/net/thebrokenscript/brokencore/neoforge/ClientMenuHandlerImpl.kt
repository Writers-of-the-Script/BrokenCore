package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.ScreenFactory
import net.thebrokenscript.brokencore.api.registry.handlers.ClientMenuHandler

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
object ClientMenuHandlerImpl : ClientMenuHandler.Consumer {
    private val screenQueue = mutableListOf<(RegisterMenuScreensEvent) -> Unit>()
    private var registeredScreens = false

    @JvmStatic
    @SubscribeEvent
    fun registerScreens(event: RegisterMenuScreensEvent) {
        if (registeredScreens) return

        ClientMenuHandler.pushScreens(this, false)

        BCNeoForge.LOGGER.info("Registering menu screens!")

        screenQueue.forEach { it(event) }
        registeredScreens = true
    }

    override fun <M : AbstractContainerMenu, S> registerScreen(
        menuType: () -> MenuType<M>, screen: ScreenFactory<M, S>
    ) where S : Screen, S : MenuAccess<M> {
        if (registeredScreens) {
            throw IllegalStateException("Menu screens have already been registered, cannot re-register!")
        }

        screenQueue.add {
            it.register(menuType(), screen::create)
        }
    }
}