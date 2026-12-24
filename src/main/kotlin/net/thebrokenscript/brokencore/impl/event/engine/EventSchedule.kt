package net.thebrokenscript.brokencore.impl.event.engine

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.saveddata.SavedData
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import kotlin.math.floor

class EventSchedule : SavedData() {
    private var day: Long = -1L

    private var slots: MutableList<Long> = mutableListOf()

    private var lastFired: Long? = null

    fun isDue(gameTime: Long, perDay: Float, random: RandomSource): Boolean {
        val today = Math.floorDiv(gameTime, TICKS_PER_DAY)

        if (today != day) {
            day = today
            slots = generate(today, perDay, random, gameTime)
            setDirty()
        }

        val next = slots.firstOrNull() ?: return false
        if (gameTime < next) return false

        val last = lastFired
        if (last != null && gameTime - last < MIN_GAP_TICKS) {
            dropIfStale(gameTime, next)
            return false
        }

        return true
    }

    fun consume(gameTime: Long) {
        if (slots.isEmpty()) return
        slots.removeAt(0)
        lastFired = gameTime
        setDirty()
    }

    fun skip(gameTime: Long) {
        val next = slots.firstOrNull() ?: return

        if (BCConfigs.server.events.eventDebug) {
            //BrokenCore.LOGGER.debug("event schedule: slot {} due but skipped at {}", next, gameTime)
        }

        dropIfStale(gameTime, next)
    }

    fun currentDay(): Long = day

    fun pendingSlots(): List<Long> = slots.toList()

    fun lastFiredAt(): Long? = lastFired

    fun reset() {
        day = -1L
        slots.clear()
        setDirty()
    }

    private fun dropIfStale(gameTime: Long, next: Long) {
        if (gameTime - next <= SLOT_GRACE_TICKS) return

        slots.removeAt(0)
        setDirty()

        if (BCConfigs.server.events.eventDebug) {
            BrokenCore.LOGGER.debug("event schedule: dropped stale slot at {} (now {})", next, gameTime)
        }
    }

    private fun generate(day: Long, perDay: Float, random: RandomSource, now: Long): MutableList<Long> {
        val dayStart = day * TICKS_PER_DAY
        val dayEnd = dayStart + TICKS_PER_DAY

        var count = stochasticRound(perDay, random)
        if (count <= 0) {
            logSchedule(day, emptyList(), dayStart)
            return mutableListOf()
        }

        val windowStart = maxOf(dayStart, now)
        val remaining = dayEnd - windowStart
        if (remaining <= MIN_GAP_TICKS) {
            logSchedule(day, emptyList(), dayStart)
            return mutableListOf()
        }

        count = (count * remaining / TICKS_PER_DAY).toInt().coerceAtLeast(1)
        count = count.coerceAtMost((remaining / MIN_GAP_TICKS).toInt().coerceAtLeast(1))

        val segment = remaining.toDouble() / count
        val margin = (segment * SEGMENT_MARGIN).coerceAtLeast(MIN_GAP_TICKS / 2.0)

        val result = MutableList(count) { i ->
            val lo = windowStart + (i * segment + margin).toLong()
            val hi = windowStart + ((i + 1) * segment - margin).toLong()
            if (hi <= lo) lo else lo + random.nextInt((hi - lo).toInt())
        }

        var floor = lastFired?.plus(MIN_GAP_TICKS) ?: Long.MIN_VALUE
        for (i in result.indices) {
            if (result[i] < floor) result[i] = floor
            floor = result[i] + MIN_GAP_TICKS
        }

        result.retainAll { it < dayEnd }

        logSchedule(day, result, dayStart)
        return result
    }

    private fun logSchedule(day: Long, result: List<Long>, dayStart: Long) {
        if (!BCConfigs.server.events.eventDebug) return

        if (result.isEmpty()) {
            BrokenCore.LOGGER.debug("event schedule day {} -> no events", day)
        } else {
            BrokenCore.LOGGER.debug(
                "event schedule day {} -> {} event(s) at {}",
                day,
                result.size,
                result.joinToString { "%.2fh".format((it - dayStart) / 1000.0) }
            )
        }
    }

    private fun stochasticRound(value: Float, random: RandomSource): Int {
        if (value <= 0f) return 0
        val whole = floor(value).toInt()
        return if (random.nextFloat() < value - whole) whole + 1 else whole
    }

    override fun save(tag: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
        tag.putLong("day", day)
        tag.putLongArray("slots", slots.toLongArray())
        lastFired?.let { tag.putLong("last_fired", it) }
        return tag
    }

    companion object {
        const val MIN_GAP_TICKS = 1000L

        const val SLOT_GRACE_TICKS = 1200L

        const val SEGMENT_MARGIN = 0.2

        private const val TICKS_PER_DAY = Level.TICKS_PER_DAY.toLong()

        @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        val FACTORY = Factory(::EventSchedule, ::load, null)

        fun idFor(namespace: String) = "brokencore_event_schedule_$namespace"

        @Suppress("unused")
        private fun load(tag: CompoundTag, registries: HolderLookup.Provider) = EventSchedule().apply {
            day = tag.getLong("day")
            slots = tag.getLongArray("slots").toMutableList()
            lastFired = tag.getLong("last_fired").takeIf { tag.contains("last_fired") && it != Long.MIN_VALUE }
        }
    }
}