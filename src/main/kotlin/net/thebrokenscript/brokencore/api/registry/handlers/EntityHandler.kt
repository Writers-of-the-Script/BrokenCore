package net.thebrokenscript.brokencore.api.registry.handlers

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.thebrokenscript.brokencore.api.entity.SpawnConditions
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry

/**
 * Handles loader-specific [Entity]-related functions, like registering attributes and spawn placements.
 */
object EntityHandler {
    /**
     * A map of [EntityEntry]s to attributes that are waiting to be registered.
     */
    internal val attrs = mutableMapOf<EntityEntry<*>, () -> AttributeSupplier.Builder>()

    /**
     * A map of [EntityEntry]s to spawn placements that are waiting to be registered.
     */
    internal val spawns = mutableMapOf<EntityEntry<*>, () -> SpawnConditions>()

    /**
     * Push all objects to the [Consumer].
     */
    fun pushAll(cons: Consumer) {
        pushAttrs(cons)
        pushSpawns(cons)
    }

    /**
     * Push attributes to the [Consumer].
     */
    fun pushAttrs(cons: Consumer) {
        attrs.forEach { (entry, attrs) -> cons.attrs(entry, attrs) }
    }

    /**
     * Push spawn conditions to the [Consumer].
     */
    fun pushSpawns(cons: Consumer) {
        spawns.forEach { (entry, spawns) -> cons.spawns(entry, spawns) }
    }

    /**
     * A consumer for registering things for the [EntityHandler].
     */
    interface Consumer {
        /**
         * Register attributes for an [EntityEntry] to whatever loader-specific registry exists for them.
         */
        fun attrs(entry: EntityEntry<*>, attrs: () -> AttributeSupplier.Builder)

        /**
         * Register spawn placements for an [EntityEntry] to whatever loader-specific registry exists for them.
         */
        fun spawns(entry: EntityEntry<*>, spawns: () -> SpawnConditions)
    }
}