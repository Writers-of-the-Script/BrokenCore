package net.thebrokenscript.brokencore.neoforge

import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.Entity
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.thebrokenscript.brokencore.api.registry.handlers.ClientEntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import java.util.function.Supplier

@SideOnly(Side.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
object ClientEntityHandlerImpl {
    private var registeredRenderers = false
    private var registeredLayers = false

    @JvmStatic
    @SubscribeEvent
    fun registerRenderers(event: EntityRenderersEvent.RegisterRenderers) {
        if (registeredRenderers) return
        registeredRenderers = true

        BCNeoForge.LOGGER.info("Registering entity renderers!")

        ClientEntityHandler.pushRenderers(object : ClientEntityHandler.Consumer {
            override fun <T : Entity> renderer(entry: EntityEntry<T>, renderer: () -> EntityRendererProvider<T>) {
                event.registerEntityRenderer(entry.get(), renderer())
            }

            override fun layer(loc: ModelLayerLocation, def: Supplier<LayerDefinition>) = Unit
        }, live = false)
    }

    @JvmStatic
    @SubscribeEvent
    fun registerLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        if (registeredLayers) return
        registeredLayers = true

        BCNeoForge.LOGGER.info("Registering model layers!")

        ClientEntityHandler.pushLayers(object : ClientEntityHandler.Consumer {
            override fun <T : Entity> renderer(entry: EntityEntry<T>, renderer: () -> EntityRendererProvider<T>) = Unit

            override fun layer(loc: ModelLayerLocation, def: Supplier<LayerDefinition>) {
                event.registerLayerDefinition(loc, def)
            }
        }, live = false)
    }
}
