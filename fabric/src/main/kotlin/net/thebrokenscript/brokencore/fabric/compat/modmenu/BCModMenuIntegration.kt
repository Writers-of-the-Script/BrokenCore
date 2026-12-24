package net.thebrokenscript.brokencore.fabric.compat.modmenu

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.api.client.config.BrokenConfigScreen
import net.thebrokenscript.brokencore.impl.config.BCConfigs

class BCModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> = ConfigScreenFactory<Screen> { parent ->
        BrokenConfigScreen(
            BCConfigs, parent, Component.literal("BrokenCore")
        )
    }
}
