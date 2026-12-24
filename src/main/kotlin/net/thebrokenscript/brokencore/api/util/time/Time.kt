package net.thebrokenscript.brokencore.api.util.time

object Time {
    const val MINS_PER_DAY: Int = 20
    const val SECS_PER_DAY: Int = MINS_PER_DAY * 60
    const val TICKS_PER_DAY: Int = SECS_PER_DAY * 20

    /**
     * Convert in-game days to ticks.
     */
    fun days(days: Int) = TICKS_PER_DAY * days
}
