package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.BlockItem
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.datagen.providers.BCBlockItemModelProvider
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

/**
 * A simple builder for a [BlockItem].
 */
@RegistryDslMarker
open class BlockItemBuilder<B : Block>(parent: BrokenReg, name: String) :
    BaseItemBuilder<BlockItem, BCBlockItemModelProvider<B>, BlockItemBuilder<B>>(
        parent, name, { BlockItem(BuiltInRegistries.BLOCK.get(parent.id(name)), it) }) {
    /**
     * The block that we are registering. It is highly discouraged to use this, since it may throw an exception
     * when not used as part of a callback.
     */
    val block get() = BuiltInRegistries.BLOCK.get(parent.id(name))

    override fun model(builder: InstanceConsumer<BCBlockItemModelProvider<B>>) = apply {
        parent.data.itemModels.register {
            BCBlockItemModelProvider<B>(it, parent, id).gluedApply(builder).registerModels()
        }
    }
}
