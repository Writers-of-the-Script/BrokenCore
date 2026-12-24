package net.thebrokenscript.brokencore.fabric

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.registry.handlers.ClientEntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import java.util.function.Supplier

@Environment(EnvType.CLIENT)
@SideOnly(Side.CLIENT)
object ClientEntityHandlerImpl : ClientEntityHandler.Consumer {
    override fun <T : Entity> renderer(
        entry: EntityEntry<T>, renderer: () -> EntityRendererProvider<T>
    ) {
        EntityRendererRegistry.register(entry.get(), renderer())
    }

    override fun layer(loc: ModelLayerLocation, def: Supplier<LayerDefinition>) {
        EntityModelLayerRegistry.registerModelLayer(loc) { def.get() }
    }
}
