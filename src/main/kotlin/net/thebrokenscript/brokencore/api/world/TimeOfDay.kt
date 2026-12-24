package net.thebrokenscript.brokencore.api.world

import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.LevelAccessor
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.impl.registry.BCPackets

/**
 * A utility for setting the time of day without resetting the day counter.
 */
enum class TimeOfDay(val time: Long) {
    DAY(1000), NOON(6000), NIGHT(13000), MIDNIGHT(18000);

    /**
     * Set this as the time of day for a level.
     */
    fun set(level: LevelAccessor) {
        if (level is ServerLevel) this.set(level)
    }

    /**
     * Set this as the time of day for a ServerLevel.
     */
    fun set(level: ServerLevel) {
        TimeOfDay.set(level, this)
    }

    /**
     * Set the fake time of day, visually, for all players.
     */
    fun setFake() {
        PacketSender.sendToAllPlayers(BCPackets.FAKE_TIME_OF_DAY.of(time, true))
    }

    /**
     * Disable the fake time of day, visually, for all players.
     */
    fun disableFake() {
        PacketSender.sendToAllPlayers(BCPackets.FAKE_TIME_OF_DAY.of(time, false))
    }

    /**
     * Set the fake time of day, visually, for a specific set of players.
     */
    fun setFake(vararg players: ServerPlayer) {
        players.forEach { PacketSender.sendToPlayer(it, BCPackets.FAKE_TIME_OF_DAY.of(time, true)) }
    }

    /**
     * Disable the fake time of day, visually, for a specific set of players.
     */
    fun disableFake(vararg players: ServerPlayer) {
        players.forEach { PacketSender.sendToPlayer(it, BCPackets.FAKE_TIME_OF_DAY.of(time, false)) }
    }

    companion object {
        private const val TICKS_PER_DAY = 20 * 60 * 20 // 20 minutes * 60 seconds * 20 ticks per second

        /**
         * Set the time of day for a level.
         */
        fun set(level: LevelAccessor, target: TimeOfDay) {
            if (level is ServerLevel) set(level, target.time)
        }

        /**
         * Set the time of day for a ServerLevel.
         */
        fun set(level: ServerLevel, target: Long) {
            val currentTime = level.dayTime
            val currentTimeInDay = currentTime % TICKS_PER_DAY

            if (currentTimeInDay > target) {
                val needed = TICKS_PER_DAY - currentTimeInDay + target

                level.dayTime += needed
            } else if (target > currentTimeInDay) {
                level.dayTime += target - currentTimeInDay
            }
        }

        /**
         * Set the fake time of day, visually, for all players.
         */
        fun setFake(target: TimeOfDay) {
            target.setFake()
        }

        /**
         * Set the fake time of day, visually, for a specific set of players.
         */
        fun setFake(target: TimeOfDay, vararg players: ServerPlayer) {
            target.setFake(*players)
        }

        /**
         * Set the fake time of day from a number, visually, for all players.
         */
        fun setFake(target: Int) {
            PacketSender.sendToAllPlayers(BCPackets.FAKE_TIME_OF_DAY.of(target, true))
        }

        /**
         * Set the fake time of day from a number, visually, for a specific set of players.
         */
        fun setFake(target: Int, vararg players: ServerPlayer) {
            players.forEach { PacketSender.sendToPlayer(it, BCPackets.FAKE_TIME_OF_DAY.of(target, true)) }
        }

        /**
         * Disable the fake time of day, visually, for all players.
         */
        fun disableFake(target: TimeOfDay) {
            target.disableFake()
        }

        /**
         * Disable the fake time of day, visually, for a specific set of players.
         */
        fun disableFake(target: TimeOfDay, vararg players: ServerPlayer) {
            target.disableFake(*players)
        }
    }
}