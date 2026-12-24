package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.thebrokenscript.brokencore.api.dsl.chain
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.MenuConstructor
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.ScreenFactory
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.entries.CustomMenuType
import net.thebrokenscript.brokencore.api.registry.handlers.ClientMenuHandler
import net.thebrokenscript.brokencore.api.registry.objects.MenuEntry
import net.thebrokenscript.brokencore.api.util.Side

/**
 * A builder for an [AbstractContainerMenu] object.
 */
@RegistryDslMarker
open class MenuBuilder<M : AbstractContainerMenu>(
    parent: BrokenReg, name: String, protected val ctor: MenuConstructor<M>
) : AbstractBuilder<MenuBuilder<M>, MenuType<*>, CustomMenuType<M>, MenuEntry<M>>(
    parent, Registries.MENU, name
) {
    /**
     * A register callback for the client-side.
     * This is done to fix some fuckery because of @[net.neoforged.api.distmarker.OnlyIn].
     */
    protected var clientRegisterCallback: (MenuEntry<M>) -> Unit = {}

    /**
     * The feature flags of the menu.
     */
    @JvmField
    var featureFlags: FeatureFlagSet = FeatureFlags.DEFAULT_FLAGS

    /**
     * Set the [ScreenFactory] for this menu.
     */
    fun <S> setScreen(value: () -> () -> ScreenFactory<M, S>) where S : Screen, S : MenuAccess<M> {
        PlatformUtil.runWhenOn(Side.CLIENT) {
            {
                value.let { value ->
                    clientRegisterCallback = clientRegisterCallback.chain {
                        ClientMenuHandler.add(name, ClientMenuHandler.ScreenInfo(it::get, value()()))
                    }
                }
            }
        }
    }

    override fun onRegistered(entry: MenuEntry<M>) {
        PlatformUtil.runWhenOn(Side.CLIENT) { { clientRegisterCallback(entry) } }
    }

    override fun createObject(): CustomMenuType<M> = CustomMenuType(ctor, featureFlags)
    override fun createEntry(key: ResourceKey<MenuType<*>>): MenuEntry<M> = MenuEntry(key)
}