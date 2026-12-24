package net.thebrokenscript.brokencore.api.client.event

import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.event.GameEvent
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents.PlayerData

object ClientPlayerEvents {
    @JvmField
    val CONNECT = GameEvent<ClientPlayerData>()

    @JvmField
    val DISCONNECT = GameEvent<ClientPlayerData>()

    @JvmField
    val CHANGE_DIMENSION = GameEvent<ChangeDimensionClient>()

    class ChangeDimensionClient(
        player: Player, val from: ResourceKey<Level>, val to: ResourceKey<Level>
    ) : PlayerData(player)

    open class ClientPlayerData(val player: LocalPlayer)
}