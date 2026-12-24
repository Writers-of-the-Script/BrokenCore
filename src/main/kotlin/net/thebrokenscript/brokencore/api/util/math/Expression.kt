package net.thebrokenscript.brokencore.api.util.math

import net.thebrokenscript.brokencore.api.dsl.invoke
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import java.util.*
import kotlin.math.*


@Suppress("Unused")
class Expression private constructor(private val list: List<Any>) {
    private val references = hashMapOf<String, () -> Number>()
    private val functions = hashMapOf<String, Pair<Function<Number>, Int>>()
    private class EmptyParenthesis: RuntimeException()
    private class EmptyParam: RuntimeException()
    private class MissingBefore: RuntimeException()
    private class UnknownFunction: RuntimeException()
    private class UnknownReference: RuntimeException()
    private class EvaluationFail: RuntimeException()
    private typealias N = Number

    fun tryEvaluate() = try {evaluate()} catch (_: Exception) {null}
    class ByteArrayClassLoader : ClassLoader() {
        fun defineClass(name: String?, b: ByteArray): Class<*>? {
            return defineClass(name, b, 0, b.size)
        }
    }

    fun evaluate(): Number {
        class Holder(val number: Number?, val op: Int?, val params: MutableList<Number>, val funcName: String?)

        var i = 0

        val stack = Stack<Holder>()
        var op: Int? = null
        var params = mutableListOf<Number>()
        var lastNumber: Number? = null
        var funcName: String? = null
        var current: Number? = null

        while (i < list.size) {
            when(val entry = list[i++]) {
                is OpCodes -> if (entry.opIndex != -1) op = entry.opIndex else when(entry) {
                    OpCodes.NEG -> op = -1
                    OpCodes.PSH, OpCodes.FUN -> {
                        stack.push(Holder(current, op, params, funcName))
                        current = null
                        lastNumber = null
                        params = mutableListOf()
                        op = null
                    }
                    OpCodes.POP, OpCodes.END -> {
                        val last = if (entry == OpCodes.END) {
                            (val first, val second) = builtIn[funcName ?: err()] ?: functions[funcName] ?: throw UnknownFunction()
                            first.invoke(params, second)
                        } else current ?: throw EmptyParenthesis()
                        stack.pop()
                        val popped = stack.peek()
                        op = popped.op
                        current = last
                        params = popped.params
                        funcName = popped.funcName
                        lastNumber = popped.number
                    }
                    OpCodes.SEP -> params.add(current ?: throw EmptyParam())
                    else -> err()
                }
                is Number -> current =
                    if (op == -1) safeNegate(entry) else
                        if (op != null) safeOp(op, lastNumber ?: throw MissingBefore(), entry)
                        else entry
                is String -> {
                    val next = list.getOrNull(i + 1)
                    if (next == OpCodes.FUN) funcName = entry
                    else current = (references[entry] ?: throw UnknownReference()).invoke()
                }
            }
        }
        return current ?: throw EvaluationFail()
    }

    fun bindReference(name: String, getter: () -> Number) {references[name] = getter}

    fun bindFunction(name: String, fn: (N) -> N) {functions[name] = fn to 1}
    fun bindFunction(name: String, fn: (N,N) -> N) {functions[name] = fn to 2}
    fun bindFunction(name: String, fn: (N,N,N) -> N) {functions[name] = fn to 3}
    fun bindFunction(name: String, fn: (N,N,N,N) -> N) {functions[name] = fn to 4}
    fun bindFunction(name: String, fn: (N,N,N,N,N) -> N) {functions[name] = fn to 5}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N) -> N) {functions[name] = fn to 6}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N) -> N) {functions[name] = fn to 7}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 8}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 9}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 10}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 11}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 12}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 13}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 14}
    fun bindFunction(name: String, fn: (N,N,N,N,N,N,N,N,N,N,N,N,N,N,N) -> N) {functions[name] = fn to 15}

    private enum class OpCodes(val opIndex: Int = -1) {
        ADD(0),
        SUB(1),
        MUL(2),
        DIV(3),
        REM(4),
        POW(5),
        NEG,
        FUN,
        END,
        PSH,
        POP,
        SEP,
        NIL
    }

    companion object {
        private val valueChar = Regex("[a-zA-Z0-9._]")
        private val numbers = Regex("[0-9]")
        private val whitespaceRegex = Regex("\\s")
        private fun err(): Nothing = throw RuntimeException("This should never happen")

        fun parse(string: String) {
            var i = 0
            fun subParse(funcMode: Boolean = false): MutableList<Any> {
                var lastIsOp = false
                var currentOp = OpCodes.NIL
                var currentIsInt = false
                var currentIsDecimal = false
                var lastAccum = ""
                var lastWasAccum = false
                val accum = StringBuilder()
                val result = mutableListOf<Any>()
                var lastPrecedence = 0
                var depth = 0
                val funcStack = Stack<Boolean>()
                funcStack.push(false)

                fun checkAccum(clear: Boolean = true) {
                    if (lastAccum.isNotEmpty()) {
                        lastWasAccum = true
                        result.add(if (currentIsInt) lastAccum.toLong()
                        else if (currentIsDecimal) lastAccum.toDouble()
                        else if (lastAccum.lowercase() == "pi") PI
                        else if (lastAccum.lowercase() == "-pi") -PI
                        else lastAccum)
                    } else lastWasAccum = false
                    if (clear) {
                        lastAccum = accum.toString()
                        accum.clear()
                    }
                }
                fun reset(clear: Boolean = true) {
                    checkAccum(clear)
                    if (clear) {
                        currentIsDecimal = false
                        currentIsInt = true
                        lastIsOp = when(currentOp) {
                            OpCodes.POP, OpCodes.NEG -> false
                            else -> true
                        }
                    }
                }


                fun skipWhitespace(clear: Boolean = true) {
                    var reset = false
                    while(whitespaceRegex.matches(string[i].toString())) {
                        reset = true
                        i++
                    }
                    if (reset) reset(clear)
                }
                fun checkChar(char: Char): Pair<Boolean, OpCodes?> {
                    var toAdd: OpCodes? = null
                    fun OpCodes.updatePrecedence(): OpCodes {
                        val newPrecedence = when(this) {
                            OpCodes.ADD, OpCodes.SUB -> 0
                            OpCodes.DIV, OpCodes.MUL -> 1
                            OpCodes.NEG -> 2
                            OpCodes.POW -> 3
                            else -> lastPrecedence
                        }
                        if (newPrecedence > lastPrecedence) toAdd = OpCodes.PSH
                        if (newPrecedence < lastPrecedence) toAdd = OpCodes.POP
                        lastPrecedence = newPrecedence
                        return this
                    }
                    val result = when(char) {
                        '(' -> currentOp = OpCodes.PSH
                        ')' -> currentOp = OpCodes.POP
                        ',' -> currentOp = OpCodes.SEP
                        '+' -> currentOp = OpCodes.ADD.updatePrecedence()
                        '-' -> currentOp = (if (!lastIsOp) OpCodes.SUB else OpCodes.NEG).updatePrecedence()
                        '*' -> currentOp = OpCodes.MUL.updatePrecedence()
                        '/' -> currentOp = OpCodes.DIV.updatePrecedence()
                        '%' -> currentOp = OpCodes.REM.updatePrecedence()
                        '^' -> currentOp = OpCodes.POW.updatePrecedence()
                        else -> false
                    } != false

                    return result to toAdd
                }

                fun op(): Any {
                    val checked = checkChar(string[i])
                    if (checkChar(string[i]).first) {
                        reset()
                        when(currentOp) {
                            OpCodes.PSH -> if (lastWasAccum) {
                                result.add(OpCodes.FUN)
                                funcStack.push(true)
                                i++
                                depth++
                                result.addAll(subParse(true))
                            } else {
                                result.add(currentOp)
                                funcStack.push(false)
                                i++
                                depth++
                                result.addAll(subParse(false))
                            }
                            OpCodes.POP -> {
                                result.add(if (funcStack.peek()) OpCodes.END else currentOp)
                                funcStack.pop()
                                i++
                                depth--
                                if (depth < 0) throw RuntimeException("Trailing parenthesis")
                                return 2
                            }

                            OpCodes.SEP -> if (funcMode) result.add(currentOp) else throw RuntimeException("Cannot use commas outside of functions")
                            else -> {
                                result.add(currentOp)
                                checked.second?.let {
                                    result.add(it)
                                }
                            }
                        }
                        i++
                        return 1
                    }
                    return 0
                }
                fun accumulate() {
                    while (i < string.length && valueChar.matches(string[i].toString())) {
                        val ch = string[i++]
                        if (ch == '.') {
                            currentIsInt = false
                            currentIsDecimal = true
                        } else if (!numbers.matches(ch.toString())) {
                            currentIsDecimal = false
                            currentIsInt = false
                        }
                        accum.append(ch)
                    }
                }

                while (i < string.length) {
                    reset()
                    skipWhitespace(false)
                    when(op()) {
                        1 -> continue
                        2 -> return result
                    }
                    accumulate()
                }
                return result
            }
        }

        private val builtIn = hashMapOf(
            "abs" to (::safeAbs to 1),
            "sinh" to (::sinh to 1),
            "cosh" to (::cosh to 1),
            "tanh" to (::tanh to 1),
            "asinh" to (::asinh to 1),
            "acosh" to (::acosh to 1),
            "atanh" to (::atanh to 1),
            "sin" to (::sin to 1),
            "cos" to (::cos to 1),
            "tan" to (::tan to 1),
            "asin" to (::asin to 1),
            "acos" to (::acos to 1),
            "atan" to (::atan to 1),
            "sign" to (::sign to 1),
            "round" to (::round to 1),
            "floor" to (::floor to 1),
            "ceil" to (::ceil to 1),
            "truncate" to (::truncate to 1),
            "log10" to (::log10 to 1),
            "ln" to (::ln to 1),
            "exp" to (::exp to 1),
            "sqrt" to (::sqrt to 1),
            "cbrt" to (::cbrt to 1),
            "atan2" to (::atan2 to 2),
            "hypot" to (::hypot to 2),
            "safeMin" to (::safeMin to 2),
            "safeMax" to (::safeMax to 2),
        )

        fun checkInt(a: Number, b: Number): Pair<Long, Long>? =
            if (a is Long && b is Long) return a to b
            else null
        private fun safeMin(a: Number, b: Number): Number =
            checkInt(a, b)?.let { [a, b] ->
                min(a, b)
            } ?: min(a.toDouble(), b.toDouble())
        private fun safeAbs(a: Number): Number =
            when(a) {
                is Long -> abs(a)
                is Double -> abs(a)
                else -> throw RuntimeException("This should never happen")
            }
        private fun safeMax(a: Number, b: Number): Number =
            checkInt(a, b)?.let { [a, b] ->
                max(a, b)
            } ?: max(a.toDouble(), b.toDouble())

        private fun safeNegate(number: Number): Number = when(number) {
            is Long -> -number
            is Double -> -number
            else -> throw RuntimeException("This should never happen")
        }


        private fun safeOp(op: Int, a: Number, b: Number) = ops[
            if (checkInt(a, b) != null) 0
            else 1
        ][op](a, b)
        @Suppress("UNCHECKED_CAST")
        private val ops: Array<Array<(Number, Number) -> Number>> = arrayOf(
            arrayOf(
                {a: Long, b: Long -> a + b},
                {a: Long, b: Long -> a - b},
                {a: Long, b: Long -> a * b},
                {a: Long, b: Long -> a / b},
                {a: Long, b: Long -> a % b},
                {a: Long, b: Long -> a.toDouble().pow(b.toInt())},
            ),
            arrayOf(
                {a: Double, b: Double -> a + b},
                {a: Double, b: Double -> a - b},
                {a: Double, b: Double -> a * b},
                {a: Double, b: Double -> a / b},
                {a: Double, b: Double -> a % b},
                {a: Double, b: Double -> a.pow(b)},
            )
        ) as Array<Array<(Number, Number) -> Number>>
    }
}