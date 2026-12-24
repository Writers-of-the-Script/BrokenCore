package net.thebrokenscript.brokencore.api.util

import java.util.*
import kotlin.random.Random

/**
 * The funny
 */
object UwuManager {
    private val NUMBERS =
        intArrayOf(69, 420, 666, 6669, 2025, 2020, 4311, 8008, 111, 999, 2312, 5808, 8690, 1001, 4, 5, 21, 8)

    private const val MAX_CHANCE = 100000

    @JvmStatic
    fun shouldBeUwu() = Random.nextInt(0, MAX_CHANCE) == NUMBERS.random() || (Calendar.getInstance()
        // This is April 1st. Don't question it.
        // ------------------------------------------------------------------
        // me when april is actually month #3 because of zero-based indexing:
        // why is java like this
        .get(Calendar.DAY_OF_MONTH) == 1 && Calendar.getInstance().get(Calendar.MONTH) == 3)
}
