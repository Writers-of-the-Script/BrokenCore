package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.SpawnPlacements
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.thebrokenscript.brokencore.api.entity.SpawnConditions
import net.thebrokenscript.brokencore.api.registry.handlers.EntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry

object EntityHandlerImpl : EntityHandler.Consumer {
    @Suppress("UNCHECKED_CAST")
    override fun attrs(entry: EntityEntry<*>, attrs: () -> AttributeSupplier.Builder) {
        FabricDefaultAttributeRegistry.register(entry.get() as EntityType<LivingEntity>, attrs())
    }

    @Suppress("UNCHECKED_CAST")
    override fun spawns(entry: EntityEntry<*>, spawns: () -> SpawnConditions) {
        val cond = spawns()
        SpawnPlacements.register(
            entry.get() as EntityType<Mob>,
            cond.placementType,
            cond.heightmap,
            cond.predicate<Mob>()
        )
    }
}
