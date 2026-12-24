package net.thebrokenscript.brokencore.api.entity.fake_player

import com.mojang.authlib.GameProfile
import net.minecraft.client.multiplayer.PlayerInfo
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import java.util.*

@SideOnly(Side.CLIENT)
object ClientCustomPlayerManager {
    @JvmField
    val playerInfos = mutableMapOf<UUID, PlayerInfo>()

    @JvmStatic
    fun getByName(name: String): PlayerInfo? = playerInfos.values.firstOrNull { it.profile.name.equals(name, true) }

    @JvmStatic
    fun getByUUID(uuid: UUID): PlayerInfo? = playerInfos[uuid]

    @JvmStatic
    fun add(profile: GameProfile) {
        playerInfos[profile.id] = PlayerInfo(profile, false)
    }

    @JvmStatic
    fun remove(uuid: UUID) = playerInfos.remove(uuid)
}