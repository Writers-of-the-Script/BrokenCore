package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.color.block.BlockColor
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockHandler
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntry
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
object BlockHandlerImpl {
    @JvmStatic
    @SubscribeEvent
    fun registerBlockColors(event: RegisterColorHandlersEvent.Block) {
        BCNeoForge.LOGGER.info("Registering block color handlers!")

        ClientBlockHandler.pushColorHandlers(object : ClientBlockHandler.Consumer {
            override fun color(entry: BlockEntry<*>, handler: () -> BlockColor) {
                event.register(handler(), entry.get())
            }
        }, live = false)
    }
}