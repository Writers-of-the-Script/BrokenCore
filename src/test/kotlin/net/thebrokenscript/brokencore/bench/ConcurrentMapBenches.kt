package net.thebrokenscript.brokencore.bench

import kotlinx.benchmark.Scope
import kotlinx.benchmark.Setup
import net.thebrokenscript.brokencore.api.util.data.ConcurrentClassInstanceMultiMap
import org.openjdk.jmh.annotations.Benchmark
import org.openjdk.jmh.annotations.State

@State(Scope.Benchmark)
class ConcurrentMapBenches {
    val itemCount = 12_000
    val map = ConcurrentClassInstanceMultiMap(TestClass::class.java)

    abstract class TestClass
    class TestA : TestClass()
    class TestB : TestClass()
    class TestC : TestClass()
    class TestD : TestClass()
    class TestE : TestClass()
    class TestF : TestClass()
    class TestG : TestClass()

    @Setup
    fun setup() {
        val opts = arrayOf(
            ::TestA,
            ::TestB,
            ::TestC,
            ::TestD,
            ::TestE,
            ::TestF,
            ::TestG,
        )

        for (i in 0 until itemCount) {
            val ent = opts.random()()

            map.add(ent)
        }
    }

    @Benchmark
    fun bench(): Int {
        return map.size
    }
}
