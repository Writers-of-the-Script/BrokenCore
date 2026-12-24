package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.world.item.Item
import net.minecraft.world.item.Item.Properties
import net.thebrokenscript.brokencore.api.datagen.providers.BCItemModelProvider
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

/**
 * A builder for any class inheriting [Item].
 */
@RegistryDslMarker
open class ItemBuilder<T : Item>(parent: BrokenReg, name: String, ctor: (Properties) -> T) :
    BaseItemBuilder<T, BCItemModelProvider<T>, ItemBuilder<T>>(parent, name, ctor) {
    override fun model(builder: InstanceConsumer<BCItemModelProvider<T>>) = apply {
        parent.data.itemModels.register {
            BCItemModelProvider<T>(it, parent, id).gluedApply(builder).registerModels()
        }
    }
}
