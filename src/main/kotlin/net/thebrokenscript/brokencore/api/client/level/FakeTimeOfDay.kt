package net.thebrokenscript.brokencore.api.client.level

import net.thebrokenscript.brokencore.api.queue.QueuedTask
import net.thebrokenscript.brokencore.api.world.TimeOfDay
import net.thebrokenscript.brokencore.impl.client.BCClient

object FakeTimeOfDay {
    @JvmField
    var TIME_OF_DAY = 0f

    @JvmField
    var IN_EFFECT = false

    private var currentTask: QueuedTask? = null

    private fun postApply() {
        currentTask?.cancel()

        currentTask = BCClient.queue.add(2 * 60 * 20) { // after 2 minutes
            IN_EFFECT = false
        }
    }

    fun set(time: Number) {
        TIME_OF_DAY = (time.toFloat() / 24000f) - 0.25f
        IN_EFFECT = true
        postApply()
    }

    fun reset() {
        TIME_OF_DAY = 0f
        IN_EFFECT = false
    }

    fun enable() {
        IN_EFFECT = true
        postApply()
    }

    fun disable() {
        IN_EFFECT = false
    }

    fun apply(data: FakeTimeOfDayInfo) {
        TIME_OF_DAY = (data.time / 24000f) - 0.25f
        IN_EFFECT = data.enabled
        postApply()
    }

    fun set(time: TimeOfDay) = set(time.time)
    fun setDay() = set(TimeOfDay.DAY)
    fun setNoon() = set(TimeOfDay.NOON)
    fun setNight() = set(TimeOfDay.NIGHT)
    fun setMidnight() = set(TimeOfDay.MIDNIGHT)

    fun tick() {
        if (!IN_EFFECT) return

        TIME_OF_DAY = (((TIME_OF_DAY + 0.25f) * 24000f + 1) / 24000f) - 0.25f
    }
}
