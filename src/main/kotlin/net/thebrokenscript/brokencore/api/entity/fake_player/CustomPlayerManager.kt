package net.thebrokenscript.brokencore.api.entity.fake_player

import com.mojang.authlib.GameProfile
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.impl.registry.BCPackets
import java.util.*

object CustomPlayerManager {
    @JvmField
    val customPlayers = mutableMapOf<UUID, ServerPlayer>()

    @JvmStatic
    fun names() = customPlayers.values.map { it.gameProfile.name }.toTypedArray()

    @JvmStatic
    fun getByName(name: String): ServerPlayer? =
        customPlayers.values.firstOrNull { it.gameProfile.name.equals(name, true) }

    @JvmStatic
    fun getByUUID(uuid: UUID): ServerPlayer? = customPlayers[uuid]

    @JvmStatic
    fun add(level: ServerLevel, profile: GameProfile) = FakePlayer(level, profile).also {
        customPlayers[profile.id] = it
        PacketSender.sendToAllPlayers(BCPackets.ADD_FAKE_PLAYER.of(profile))
    }

    @JvmStatic
    fun remove(uuid: UUID) {
        customPlayers.remove(uuid)?.discard()
        PacketSender.sendToAllPlayers(BCPackets.REMOVE_FAKE_PLAYER.of(uuid))
    }
}