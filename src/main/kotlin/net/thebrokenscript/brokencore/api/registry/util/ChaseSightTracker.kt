package net.thebrokenscript.brokencore.api.registry.util

import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.client.event.ClientPlayerEvents
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.isEntityInFovCone
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.EntityEvents
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object ChaseSightTracker {
    init {
        EntityEvents.SPAWN.on {
            if (entity.uuid == MC.player?.uuid) {
                clearAll()
            }
        }

        ClientPlayerEvents.CHANGE_DIMENSION.on {
            clearAll()
        }
    }

    private val spotted = HashSet<Int>()

    internal fun hasSeen(entity: Entity): Boolean = entity.id in spotted

    internal fun update(entity: Entity, player: LocalPlayer) {
        if (entity.id in spotted) return
        if ((player.isEntityInFovCone(entity) && player.hasLineOfSight(entity)) || player.distanceTo(entity) < 12.5) {
            spotted.add(entity.id)
        }
    }

    fun clear(entityId: Int) {
        spotted.remove(entityId)
    }

    fun clearAll() {
        spotted.clear()
    }
}