@file:JvmName("StringUtil")

package net.thebrokenscript.brokencore.api.dsl

import java.util.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

private val CLEAN_STRING_REGEX = "[^A-Za-z0-9]".toRegex()
private val SPACE_REGEX = "\\s+".toRegex()

fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() } }

fun String.capitalizeId(): String = replace("_", " ").replace("-", " ").lowercase().capitalizeWords()

fun String.isSurrounded(prefix: CharSequence, suffix: CharSequence) = startsWith(prefix) && endsWith(suffix)

fun String.flattenSpaces() = replace(SPACE_REGEX, " ")
val String.clean: String get() = replace(CLEAN_STRING_REGEX, " ").flattenSpaces().trim()

fun Int.binString(): String {
    if (this == 0) return "0"
    var i = this
    var str = ""
    while (i != 0) {
        val value = i and 1
        str += "$value"
        i = i shr 1
    }
    return str.reversed()
}
private fun String.safeSubstring(range: IntRange) =
    substring(min(max(range.first, 0), min(length, range.last))..<min(length, range.last))


fun String.binaryToHexString(): String {
    val extra = run {
        var str = ""
        repeat(length % 4) {
            str += "0"
        }
        str
    }
    var str = extra
    var tst = ""
    repeat(ceil((length / 4.0)).toInt()) {
        tst += safeSubstring(it * 4..<(it * 4) + 4)
        str += when(val slice = safeSubstring(it * 4..<(it * 4) + 4)) {
            "0000" -> "0"
            "0001" -> "1"
            "0010" -> "2"
            "0011" -> "3"
            "0100" -> "4"
            "0101" -> "5"
            "0110" -> "6"
            "0111" -> "7"
            "1000" -> "8"
            "1001" -> "9"
            "1010" -> "a"
            "1011" -> "b"
            "1100" -> "c"
            "1101" -> "d"
            "1110" -> "e"
            "1111" -> "f"
            else -> throw RuntimeException("Failed to convert binary string to hex string due to non-binary character: $slice")
        }

    }
    return str
}

fun String.hexToBinaryString(): String {
    var str = ""
    val lower = lowercase()
    lower.forEach {
        str = when(it) {
            '0' -> "0000"
            '1' -> "0001"
            '2' -> "0010"
            '3' -> "0011"
            '4' -> "0100"
            '5' -> "0101"
            '6' -> "0110"
            '7' -> "0111"
            '8' -> "1000"
            '9' -> "1001"
            'a' -> "1010"
            'b' -> "1001"
            'c' -> "1010"
            'd' -> "1011"
            'e' -> "1110"
            'f' -> "1111"
            else -> throw RuntimeException("Failed to convert hex string to binary string due to non hex character: $it")
        } + str
    }
    return str
}
fun String.indexToLineColumn(index: Int): Pair<Int, Int> {
    if (index !in indices) throw IndexOutOfBoundsException("Index $index out of string bounds")
    var currentIndex = index
    var line = 0
    var column = 0
    for (it in this) {
        if (it == '\n') {
            line++
            currentIndex -= column
            column = 0
        } else column++
        if (column >= currentIndex) break
    }
    return line to currentIndex
}
fun String.splitEscaped(delimiter: Char, escapeChar: Char, includeEscape: Boolean, hitCallback: ((index: Int) -> Unit)? = null) = buildList {
    var holder = ""
    var literalEscape = false
    var i = 0
    for (ch: Char in this@splitEscaped) {
        if (ch == escapeChar && !literalEscape) {
            literalEscape = true
            if (includeEscape) holder += ch
            i++
            continue
        }
        if (ch == delimiter && !literalEscape) {
            hitCallback?.invoke(i)
            add(holder.trim())
            holder = ""
        } else holder += ch
        literalEscape = false
        i++
    }
    add(holder)
}
