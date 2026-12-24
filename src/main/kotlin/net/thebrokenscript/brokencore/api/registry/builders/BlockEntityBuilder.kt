package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockEntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntityEntry
import net.thebrokenscript.brokencore.api.util.Side
import java.util.function.Supplier

@RegistryDslMarker
open class BlockEntityBuilder<T : BlockEntity>(
    parent: BrokenReg, name: String, private val ctor: (BlockEntityType<T>, BlockPos, BlockState) -> T
) : AbstractBuilder<BlockEntityBuilder<T>, BlockEntityType<*>, BlockEntityType<T>, BlockEntityEntry<T>>(
    parent, Registries.BLOCK_ENTITY_TYPE, name
) {
    /**
     * A register callback for the client-side.
     * This is done to fix some fuckery because of @[net.neoforged.api.distmarker.OnlyIn].
     */
    private var clientRegisterCallback: (BlockEntityEntry<T>) -> Unit = {}

    /**
     * Valid blocks the [BlockEntity] will work with.
     * If the entity is constructed for a block not in this list, the game will crash.
     */
    val validBlocks = mutableListOf<Supplier<out Block>>()

    /**
     * The [BlockEntityRendererProvider] for this block. If it is `null`, then no renderer will be registered.
     */
    var renderer: (() -> (BlockEntityRendererProvider.Context) -> BlockEntityRenderer<T>)?
        get() = null
        set(value) {
            PlatformUtil.runWhenOn(Side.CLIENT) {
                {
                    clientRegisterCallback = if (value != null) {
                        {
                            ClientBlockEntityHandler.add(ClientBlockEntityHandler.BlockEntityRendererInfo(it) {
                                BlockEntityRendererProvider { cx -> value()(cx) }
                            })
                        }
                    } else {
                        {}
                    }
                }
            }
        }

    @Suppress("UNCHECKED_CAST", "NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
    override fun createObject(): BlockEntityType<T> =
        @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        BlockEntityType.Builder.of(
            { pos, state -> ctor(BuiltInRegistries.BLOCK_ENTITY_TYPE.get(id) as BlockEntityType<T>, pos, state) },
            *validBlocks.map { it.get() }.toTypedArray()
        ).build(null)

    override fun createEntry(key: ResourceKey<BlockEntityType<*>>): BlockEntityEntry<T> = BlockEntityEntry(key)

    override fun onRegistered(entry: BlockEntityEntry<T>) {
        PlatformUtil.runWhenOn(Side.CLIENT) { { clientRegisterCallback(entry) } }
    }
}
