@file:JvmName("BooleanUtil")
package net.thebrokenscript.brokencore.api.dsl


@Suppress("NOTHING_TO_INLINE")
inline fun <T> Boolean.pick(t: T, f: T) = if (this) t else f
