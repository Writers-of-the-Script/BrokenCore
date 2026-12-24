@file:JvmName("KotlinUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.thebrokenscript.brokencore.api.util.InstanceConsumer
import net.thebrokenscript.brokencore.impl.util.InstanceConsumerGlue

fun <T> T.void() = Unit

fun <T> T.gluedApply(cons: InstanceConsumer<T>) = apply { InstanceConsumerGlue.accept(this, cons) }

fun <I> ((I) -> Boolean).negate() = { input: I -> !this(input) }
fun <T> (() -> T).chain(other: (T) -> T): () -> T = { this().run(other) }

fun <T> ((T) -> Unit).chain(other: (T) -> Unit): (T) -> Unit = {
    this(it)
    other(it)
}

fun <R, T> (R.(T) -> Unit).chain2(other: R.(T) -> Unit): R.(T) -> Unit = {
    this@chain2(it)
    other(it)
}

fun <R, A, B> (R.(A, B) -> Unit).chain3(other: R.(A, B) -> Unit): R.(A, B) -> Unit = { a, b ->
    this@chain3(a, b)
    other(a, b)
}

@JvmName("chainApply")
fun <T> (() -> T).chain(other: (T) -> Unit): () -> T = { this().apply(other) }

@JvmName("chainApplyConsumer")
fun <T> (() -> T).chain(other: InstanceConsumer<T>): () -> T =
    { this().apply { InstanceConsumerGlue.accept(this, other) } }

@JvmName("chainApply_")
fun <T> (() -> T).chainApply(other: (T) -> Unit): () -> T = { this().apply(other) }

