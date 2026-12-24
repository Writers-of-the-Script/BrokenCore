package net.thebrokenscript.brokencore.fabric

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.world.level.block.entity.BlockEntity
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockEntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntityEntry

object ClientBlockEntityHandlerImpl : ClientBlockEntityHandler.Consumer {
    override fun <T : BlockEntity> renderer(
        entry: BlockEntityEntry<T>, renderer: () -> BlockEntityRendererProvider<T>
    ) {
        BlockEntityRenderers.register(entry.get(), renderer())
    }
}
