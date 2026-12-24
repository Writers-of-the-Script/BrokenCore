package net.thebrokenscript.brokencore.api.entity.fake_player

import com.mojang.authlib.GameProfile
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ClientInformation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stat
import net.minecraft.world.Container
import net.minecraft.world.MenuProvider
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.animal.horse.AbstractHorse
import net.minecraft.world.entity.player.Player
import java.util.*

class FakePlayer(level: ServerLevel, gameProfile: GameProfile) : ServerPlayer(
    level.server, level, gameProfile, ClientInformation.createDefault()
) {
    init {
        connection = FakePlayerPacketListener(server, this)
    }

    override fun displayClientMessage(chatComponent: Component, actionBar: Boolean) {}
    override fun isInvisible(): Boolean = true
    override fun setInvisible(invisible: Boolean) = setSharedFlag(5, true)
    override fun awardStat(stat: Stat<*>, amount: Int) {}
    override fun isInvulnerableTo(source: DamageSource) = true
    override fun canHarmPlayer(player: Player) = false
    override fun die(source: DamageSource) {}
    override fun tick() {}
    override fun updateOptions(info: ClientInformation) {}
    override fun openMenu(menu: MenuProvider?): OptionalInt = OptionalInt.empty()
    override fun openHorseInventory(horse: AbstractHorse, container: Container) {}
    override fun startRiding(entity: Entity, force: Boolean) = false
}