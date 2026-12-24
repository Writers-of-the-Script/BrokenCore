@file:Suppress("Unused")
package net.thebrokenscript.brokencore.api.dsl

@Suppress("UNCHECKED_CAST")
private fun <T> Function<T>.invokeInternal(p: List<*>): T {
    return try {
        when(this) {
            is F0<*> -> (this as F0<T>).invoke()
            is F1<*> -> (this as F1<T>).invoke(p[0])
            is F2<*> -> (this as F2<T>).invoke(p[0], p[1])
            is F3<*> -> (this as F3<T>).invoke(p[0], p[1], p[2])
            is F4<*> -> (this as F4<T>).invoke(p[0], p[1], p[2], p[3])
            is F5<*> -> (this as F5<T>).invoke(p[0], p[1], p[2], p[3], p[4])
            is F6<*> -> (this as F6<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5])
            is F7<*> -> (this as F7<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6])
            is F8<*> -> (this as F8<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7])
            is F9<*> -> (this as F9<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8])
            is F10<*> -> (this as F10<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9])
            is F11<*> -> (this as F11<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10])
            is F12<*> -> (this as F12<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11])
            is F13<*> -> (this as F13<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11], p[12])
            is F14<*> -> (this as F14<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11], p[12], p[13])
            is F15<*> -> (this as F15<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11], p[12], p[13], p[14])
            else -> throw RuntimeException("vararg function invoking only supports up to 15 parameters")
        }
    } catch (_: IndexOutOfBoundsException) {
        throw IndexOutOfBoundsException("Invalid parameter count ${p.size}. Expected at least ${parameterCount()} parameters.")
    }
}

fun <T> Function<T>.parameterCount() = when(this) {
    is F0<*> -> 0
    is F1<*> -> 1
    is F2<*> -> 2
    is F3<*> -> 3
    is F4<*> -> 4
    is F5<*> -> 5
    is F6<*> -> 6
    is F7<*> -> 7
    is F8<*> -> 8
    is F9<*> -> 9
    is F10<*> -> 10
    is F11<*> -> 11
    is F12<*> -> 12
    is F13<*> -> 13
    is F14<*> -> 14
    is F15<*> -> 15
    else -> -1
}

@Suppress("UNCHECKED_CAST")
private fun <T> Function<T>.invokeInternal(p: List<*>, pCount: Int): T {
    return try {
        when(pCount) {
            0 -> (this as F0<T>).invoke()
            1 -> (this as F1<T>).invoke(p[0])
            2 -> (this as F2<T>).invoke(p[0], p[1])
            3 -> (this as F3<T>).invoke(p[0], p[1], p[2])
            4 -> (this as F4<T>).invoke(p[0], p[1], p[2], p[3])
            5 -> (this as F5<T>).invoke(p[0], p[1], p[2], p[3], p[4])
            6 -> (this as F6<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5])
            7 -> (this as F7<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6])
            8 -> (this as F8<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7])
            9 -> (this as F9<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8])
            10 -> (this as F10<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9])
            11 -> (this as F11<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10])
            12 -> (this as F12<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11])
            13 -> (this as F13<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11], p[12])
            14 -> (this as F14<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11], p[12], p[13])
            15 -> (this as F15<T>).invoke(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11], p[12], p[13], p[14])
            else -> throw RuntimeException("vararg function invoking only supports up to 15 parameters")
        }
    } catch (_: IndexOutOfBoundsException) {
        throw IndexOutOfBoundsException("Invalid parameter count ${p.size}. Expected at least $pCount parameters.")
    }
}

operator fun <T> Function<T>.invoke(vararg params: Any?) = invokeInternal(params.toList())
operator fun <T> Function<T>.invoke(params: List<*>) = invokeInternal(params)
operator fun <T> Function<T>.invoke(params: List<*>, paramCount: Int) = invokeInternal(params, paramCount)

private typealias F0<T> = Function0<T>
private typealias F1<T> = Function1<*, T>
private typealias F2<T> = Function2<*, *, T>
private typealias F3<T> = Function3<*, *, *, T>
private typealias F4<T> = Function4<*, *, *, *, T>
private typealias F5<T> = Function5<*, *, *, *, *, T>
private typealias F6<T> = Function6<*, *, *, *, *, *, T>
private typealias F7<T> = Function7<*, *, *, *, *, *, *, T>
private typealias F8<T> = Function8<*, *, *, *, *, *, *, *, T>
private typealias F9<T> = Function9<*, *, *, *, *, *, *, *, *, T>
private typealias F10<T> = Function10<*, *, *, *, *, *, *, *, *, *, T>
private typealias F11<T> = Function11<*, *, *, *, *, *, *, *, *, *, *, T>
private typealias F12<T> = Function12<*, *, *, *, *, *, *, *, *, *, *, *, T>
private typealias F13<T> = Function13<*, *, *, *, *, *, *, *, *, *, *, *, *, T>
private typealias F14<T> = Function14<*, *, *, *, *, *, *, *, *, *, *, *, *, *, T>
private typealias F15<T> = Function15<*, *, *, *, *, *, *, *, *, *, *, *, *, *, *, T>
