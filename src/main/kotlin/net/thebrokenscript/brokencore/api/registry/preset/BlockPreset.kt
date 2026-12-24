package net.thebrokenscript.brokencore.api.registry.preset

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.builders.BlockBuilder
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntry
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

class BlockPreset<T : Block> internal constructor(internal val config: BlockBuilder<T>.(name: String, textures: Array<out String>) -> Unit, internal val ctor: (BlockBehaviour.Properties) -> T) {


    internal fun configure(name: String, reg: BrokenReg, params: Array<out String>): BlockEntry<T> {
        val builder = BlockBuilder(reg, name, ctor)

        return builder.configure {config(builder, name, params)}
    }
    internal fun configure(name: String, reg: BrokenReg, ctorOverride: (BlockBehaviour.Properties) -> T, params: Array<out String>): BlockEntry<T> {
        val builder = BlockBuilder(reg, name, ctorOverride)
        return builder.configure {config(builder, name, params)}
    }
    internal fun configure(name: String, reg: BrokenReg, config: InstanceConsumer<BlockBuilder<T>>, params: Array<out String>): BlockEntry<T> {
        val builder = BlockBuilder(reg, name, ctor)

        return builder.configure {
            config(builder, name, params)
            builder.gluedApply(config)

        }
    }
    internal fun configure(name: String, reg: BrokenReg, config: InstanceConsumer<BlockBuilder<T>>, ctorOverride: (BlockBehaviour.Properties) -> T, params: Array<out String>): BlockEntry<T> {
        val builder = BlockBuilder(reg, name, ctorOverride)
        return builder.configure {
            config(builder, name, params)
            builder.gluedApply(config)
        }
    }
}