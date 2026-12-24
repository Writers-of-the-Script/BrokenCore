package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockEntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntityEntry

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
object ClientBlockEntityHandlerImpl : ClientBlockEntityHandler.Consumer {
    private val rendererQueue = mutableListOf<(EntityRenderersEvent.RegisterRenderers) -> Unit>()
    private var registeredRenderers = false

    @JvmStatic
    @SubscribeEvent
    fun registerRenderers(event: EntityRenderersEvent.RegisterRenderers) {
        if (registeredRenderers) return

        ClientBlockEntityHandler.pushRenderers(this)

        BCNeoForge.LOGGER.info("Registering block entity renderers!")

        rendererQueue.forEach { it(event) }
        registeredRenderers = true
    }

    override fun <T : BlockEntity> renderer(
        entry: BlockEntityEntry<T>, renderer: () -> BlockEntityRendererProvider<T>
    ) {
        if (registeredRenderers) {
            throw IllegalStateException("Block entity renderers have already been registered, cannot re-register!")
        }

        rendererQueue.add {
            it.registerBlockEntityRenderer(entry.get(), renderer())
        }
    }
}