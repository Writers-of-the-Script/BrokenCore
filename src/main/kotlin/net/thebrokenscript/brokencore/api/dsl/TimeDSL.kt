@file:JvmName("TimeUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.thebrokenscript.brokencore.api.util.time.Time

/**
 * Get the number of ticks for `this * TICKS_PER_DAY`.
 */
val Int.gameDays: Int get() = Time.TICKS_PER_DAY * this
