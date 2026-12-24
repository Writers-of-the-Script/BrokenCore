package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import org.jetbrains.annotations.ApiStatus
import java.util.concurrent.ConcurrentHashMap

@ApiStatus.Internal
object EntityAttributeDefaults {
    private val suppliers = ConcurrentHashMap<ResourceLocation, () -> AttributeSupplier>()

    fun put(id: ResourceLocation, supplier: () -> AttributeSupplier) {
        suppliers[id] = supplier
    }

    fun get(id: ResourceLocation): (() -> AttributeSupplier)? = suppliers[id]
}