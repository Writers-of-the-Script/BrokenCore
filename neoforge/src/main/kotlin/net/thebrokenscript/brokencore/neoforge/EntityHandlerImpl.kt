package net.thebrokenscript.brokencore.neoforge

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
import net.thebrokenscript.brokencore.api.entity.SpawnConditions
import net.thebrokenscript.brokencore.api.registry.handlers.EntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry

@EventBusSubscriber
object EntityHandlerImpl : EntityHandler.Consumer {
    private val attrQueue = mutableListOf<(EntityAttributeCreationEvent) -> Unit>()
    private var registeredAttrs = false

    private val spawnsQueue = mutableListOf<(RegisterSpawnPlacementsEvent) -> Unit>()
    private var registeredSpawns = false

    @JvmStatic
    @SubscribeEvent
    fun registerAttrs(event: EntityAttributeCreationEvent) {
        if (registeredAttrs) return

        EntityHandler.pushAttrs(this)

        BCNeoForge.LOGGER.info("Registering entity attributes!")

        attrQueue.forEach { it(event) }
        registeredAttrs = true
    }

    @JvmStatic
    @SubscribeEvent
    fun registerSpawns(event: RegisterSpawnPlacementsEvent) {
        if (registeredSpawns) return

        EntityHandler.pushSpawns(this)

        BCNeoForge.LOGGER.info("Registering entity spawn conditions!")

        spawnsQueue.forEach { it(event) }
        registeredSpawns = true
    }

    @Suppress("UNCHECKED_CAST")
    override fun attrs(entry: EntityEntry<*>, attrs: () -> AttributeSupplier.Builder) {
        if (registeredAttrs) {
            throw IllegalStateException("Entity attributes have already been registered, cannot re-register!")
        }

        attrQueue.add {
            it.put(entry.get() as EntityType<LivingEntity>, attrs().build())
        }
    }

    override fun spawns(
        entry: EntityEntry<*>, spawns: () -> SpawnConditions
    ) {
        if (registeredSpawns) {
            throw IllegalStateException("Entity spawn conditions have already been registered, cannot re-register!")
        }

        spawnsQueue.add {
            val cond = spawns()

            @Suppress("UNCHECKED_CAST") it.register(
                entry.get() as EntityType<Entity>,
                cond.placementType,
                cond.heightmap,
                cond.predicate<Entity>(),
                RegisterSpawnPlacementsEvent.Operation.REPLACE
            )
        }
    }
}
