package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.registry.util.ChaseRule
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object ChaseRegistry {
    private val rules: ConcurrentHashMap<Class<out Entity>, MutableList<ChaseRule<out Entity>>> = ConcurrentHashMap()

    /**
     * Used for registering Chase Music for Entity with Chase Rules. Kotlin Example:
     * ```kt
     * ChaseRegistry.register(
     *     ChaseRule([Entity]::class.java, [Sound Event]) { entity, player ->
     *         entity.clientTargetUUID() == player.uuid // if Entity is targeting player, play Sound Event on the client
     *     }
     * )
     * ```
     *
     * Where Entity.clientTargetUUID() is helper extension built in with Broken Core API.
     * WARNING: clientTargetUUID() functionality works only IF entity has targeting goals
     */
    fun <T : Entity> register(rule: ChaseRule<T>) {
        rules.computeIfAbsent(rule.entityClass) { Collections.synchronizedList(mutableListOf()) }.add(rule)
    }

    fun allGroups() = rules.entries
}