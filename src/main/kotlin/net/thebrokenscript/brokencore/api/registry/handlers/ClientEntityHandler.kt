package net.thebrokenscript.brokencore.api.registry.handlers

import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import java.util.function.Supplier

/**
 * Handles client-side loader-specific [Entity]-related functions, like registering renderers.
 */
@SideOnly(Side.CLIENT)
object ClientEntityHandler {
    private val renderers = mutableListOf<EntityRendererInfo<*>>()
    @JvmSynthetic internal val layers = linkedMapOf<ModelLayerLocation, Supplier<LayerDefinition>>()

    private var rendererConsumer: Consumer? = null
    private var layerConsumer: Consumer? = null

    /**
     * Add a renderer. Queued until [pushRenderers], registered immediately after.
     */
    @JvmStatic
    @Synchronized
    fun add(info: EntityRendererInfo<*>) {
        val cons = rendererConsumer
        if (cons != null) info.push(cons) else renderers += info
    }

    /**
     * Add an entity layer. Queued until [pushLayers], registered immediately after.
     */
    @JvmStatic
    @Synchronized
    fun addLayer(loc: ModelLayerLocation, def: Supplier<LayerDefinition>) {
        val cons = layerConsumer
        if (cons != null) cons.layer(loc, def) else layers[loc] = def
    }

    /**
     * Push all queued objects to the [Consumer] and register everything added later directly.
     */
    fun pushAll(cons: Consumer) {
        pushRenderers(cons)
        pushLayers(cons)
    }

    /**
     * Push queued renderers to the [Consumer]; later renderers go to it directly.
     *
     * @param live `false` if the consumer is only valid during this call (e.g. a one-shot loader event);
     * later renderers are then queued again instead.
     */
    @JvmOverloads
    @Synchronized
    fun pushRenderers(cons: Consumer, live: Boolean = true) {
        renderers.forEach { it.push(cons) }
        renderers.clear()
        rendererConsumer = if (live) cons else null
    }

    /**
     * Push queued layer definitions to the [Consumer]; later layers go to it directly.
     *
     * @param live see [pushRenderers].
     */
    @JvmOverloads
    @Synchronized
    fun pushLayers(cons: Consumer, live: Boolean = true) {
        layers.forEach { (loc, def) -> cons.layer(loc, def) }
        layers.clear()
        layerConsumer = if (live) cons else null
    }

    /**
     * Information for registering an entity renderer.
     *
     * This only exists because Kotlin's generics are way too strict (which, honestly,
     * is a good thing), otherwise I'd just use pairs.
     */
    @SideOnly(Side.CLIENT)
    class EntityRendererInfo<T : Entity>(
        private val entry: EntityEntry<T>, private val renderer: () -> EntityRendererProvider<T>
    ) {
        fun push(cons: Consumer) = cons.renderer(entry, renderer)
    }

    /**
     * A consumer for registering things for the [ClientEntityHandler].
     */
    @SideOnly(Side.CLIENT)
    interface Consumer {
        /**
         * Register a renderer for an [EntityEntry] to whatever loader-specific registry exists for them.
         */
        fun <T : Entity> renderer(entry: EntityEntry<T>, renderer: () -> EntityRendererProvider<T>)

        /**
         * Register an entity layer.
         */
        fun layer(loc: ModelLayerLocation, def: Supplier<LayerDefinition>)
    }
}