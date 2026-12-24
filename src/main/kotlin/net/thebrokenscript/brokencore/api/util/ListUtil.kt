package net.thebrokenscript.brokencore.api.util

fun <T> Array<T>.allIndexed(predicate: (index: Int, T) -> Boolean): Boolean =
    mapIndexed { i, v -> i to v }.all { (i, v) -> predicate(i, v) }

fun <T> Iterable<T>.allIndexed(predicate: (index: Int, T) -> Boolean): Boolean =
    mapIndexed { i, v -> i to v }.all { (i, v) -> predicate(i, v) }
