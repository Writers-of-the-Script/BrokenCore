package net.thebrokenscript.brokencore.api.dsl

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import net.thebrokenscript.brokencore.api.dsl.clean

class StringCleanTests : FunSpec({
    val tests = mapOf(
        "hello, world!" to "hello world",
        "Hello?" to "Hello",
        "a   b" to "a b",
        "a.  b" to "a b",
        "test: ?" to "test",
        "this! is: a! long; string!" to "this is a long string"
    )

    for ((inp, out) in tests) {
        test("Clean \"$inp\"") {
            inp.clean shouldBe out
        }
    }
})