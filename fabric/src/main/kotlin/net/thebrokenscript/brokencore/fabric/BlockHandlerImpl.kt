package net.thebrokenscript.brokencore.fabric

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry
import net.minecraft.client.color.block.BlockColor
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockHandler
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntry
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@Environment(EnvType.CLIENT)
@SideOnly(Side.CLIENT)
object BlockHandlerImpl : ClientBlockHandler.Consumer {
    override fun color(entry: BlockEntry<*>, handler: () -> BlockColor) {
        ColorProviderRegistry.BLOCK.register(handler(), entry.get())
    }
}