package net.thebrokenscript.brokencore.impl.debug.util

import net.minecraft.network.codec.StreamCodec
import java.util.function.Function

@Suppress("WRONG_TYPE_FOR_JAVA_OVERRIDE", "DuplicatedCode", "TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
object BigStreamCodec {
    fun <B, C, T1, T2, T3, T4, T5, T6, T7> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        constructor: Function7<T1, T2, T3, T4, T5, T6, T7, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
            }
        }
    }

    fun <B, C, T1, T2, T3, T4, T5, T6, T7, T8> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        codec8: StreamCodec<in B, T8>,
        getter8: Function<C, T8>,
        constructor: Function8<T1, T2, T3, T4, T5, T6, T7, T8, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)
                val v8 = codec8.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7, v8)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
                codec8.encode(output, getter8.apply(value))
            }
        }
    }

    fun <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        codec8: StreamCodec<in B, T8>,
        getter8: Function<C, T8>,
        codec9: StreamCodec<in B, T9>,
        getter9: Function<C, T9>,
        constructor: Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)
                val v8 = codec8.decode(input)
                val v9 = codec9.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7, v8, v9)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
                codec8.encode(output, getter8.apply(value))
                codec9.encode(output, getter9.apply(value))
            }
        }
    }

    fun <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        codec8: StreamCodec<in B, T8>,
        getter8: Function<C, T8>,
        codec9: StreamCodec<in B, T9>,
        getter9: Function<C, T9>,
        codec10: StreamCodec<in B, T10>,
        getter10: Function<C, T10>,
        constructor: Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)
                val v8 = codec8.decode(input)
                val v9 = codec9.decode(input)
                val v10 = codec10.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
                codec8.encode(output, getter8.apply(value))
                codec9.encode(output, getter9.apply(value))
                codec10.encode(output, getter10.apply(value))
            }
        }
    }

    fun <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        codec8: StreamCodec<in B, T8>,
        getter8: Function<C, T8>,
        codec9: StreamCodec<in B, T9>,
        getter9: Function<C, T9>,
        codec10: StreamCodec<in B, T10>,
        getter10: Function<C, T10>,
        codec11: StreamCodec<in B, T11>,
        getter11: Function<C, T11>,
        constructor: Function11<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)
                val v8 = codec8.decode(input)
                val v9 = codec9.decode(input)
                val v10 = codec10.decode(input)
                val v11 = codec11.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
                codec8.encode(output, getter8.apply(value))
                codec9.encode(output, getter9.apply(value))
                codec10.encode(output, getter10.apply(value))
                codec11.encode(output, getter11.apply(value))
            }
        }
    }

    fun <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        codec8: StreamCodec<in B, T8>,
        getter8: Function<C, T8>,
        codec9: StreamCodec<in B, T9>,
        getter9: Function<C, T9>,
        codec10: StreamCodec<in B, T10>,
        getter10: Function<C, T10>,
        codec11: StreamCodec<in B, T11>,
        getter11: Function<C, T11>,
        codec12: StreamCodec<in B, T12>,
        getter12: Function<C, T12>,
        constructor: Function12<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)
                val v8 = codec8.decode(input)
                val v9 = codec9.decode(input)
                val v10 = codec10.decode(input)
                val v11 = codec11.decode(input)
                val v12 = codec12.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
                codec8.encode(output, getter8.apply(value))
                codec9.encode(output, getter9.apply(value))
                codec10.encode(output, getter10.apply(value))
                codec11.encode(output, getter11.apply(value))
                codec12.encode(output, getter12.apply(value))
            }
        }
    }

    fun <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        codec8: StreamCodec<in B, T8>,
        getter8: Function<C, T8>,
        codec9: StreamCodec<in B, T9>,
        getter9: Function<C, T9>,
        codec10: StreamCodec<in B, T10>,
        getter10: Function<C, T10>,
        codec11: StreamCodec<in B, T11>,
        getter11: Function<C, T11>,
        codec12: StreamCodec<in B, T12>,
        getter12: Function<C, T12>,
        codec13: StreamCodec<in B, T13>,
        getter13: Function<C, T13>,
        constructor: Function13<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)
                val v8 = codec8.decode(input)
                val v9 = codec9.decode(input)
                val v10 = codec10.decode(input)
                val v11 = codec11.decode(input)
                val v12 = codec12.decode(input)
                val v13 = codec13.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
                codec8.encode(output, getter8.apply(value))
                codec9.encode(output, getter9.apply(value))
                codec10.encode(output, getter10.apply(value))
                codec11.encode(output, getter11.apply(value))
                codec12.encode(output, getter12.apply(value))
                codec13.encode(output, getter13.apply(value))
            }
        }
    }

    fun <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14> composite(
        codec1: StreamCodec<in B, T1>,
        getter1: Function<C, T1>,
        codec2: StreamCodec<in B, T2>,
        getter2: Function<C, T2>,
        codec3: StreamCodec<in B, T3>,
        getter3: Function<C, T3>,
        codec4: StreamCodec<in B, T4>,
        getter4: Function<C, T4>,
        codec5: StreamCodec<in B, T5>,
        getter5: Function<C, T5>,
        codec6: StreamCodec<in B, T6>,
        getter6: Function<C, T6>,
        codec7: StreamCodec<in B, T7>,
        getter7: Function<C, T7>,
        codec8: StreamCodec<in B, T8>,
        getter8: Function<C, T8>,
        codec9: StreamCodec<in B, T9>,
        getter9: Function<C, T9>,
        codec10: StreamCodec<in B, T10>,
        getter10: Function<C, T10>,
        codec11: StreamCodec<in B, T11>,
        getter11: Function<C, T11>,
        codec12: StreamCodec<in B, T12>,
        getter12: Function<C, T12>,
        codec13: StreamCodec<in B, T13>,
        getter13: Function<C, T13>,
        codec14: StreamCodec<in B, T14>,
        getter14: Function<C, T14>,
        constructor: Function14<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, C>
    ): StreamCodec<B, C> {
        return object : StreamCodec<B, C> {
            override fun decode(input: B): C {
                val v1 = codec1.decode(input)
                val v2 = codec2.decode(input)
                val v3 = codec3.decode(input)
                val v4 = codec4.decode(input)
                val v5 = codec5.decode(input)
                val v6 = codec6.decode(input)
                val v7 = codec7.decode(input)
                val v8 = codec8.decode(input)
                val v9 = codec9.decode(input)
                val v10 = codec10.decode(input)
                val v11 = codec11.decode(input)
                val v12 = codec12.decode(input)
                val v13 = codec13.decode(input)
                val v14 = codec14.decode(input)

                return constructor.invoke(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14)
            }

            override fun encode(output: B, value: C) {
                codec1.encode(output, getter1.apply(value))
                codec2.encode(output, getter2.apply(value))
                codec3.encode(output, getter3.apply(value))
                codec4.encode(output, getter4.apply(value))
                codec5.encode(output, getter5.apply(value))
                codec6.encode(output, getter6.apply(value))
                codec7.encode(output, getter7.apply(value))
                codec8.encode(output, getter8.apply(value))
                codec9.encode(output, getter9.apply(value))
                codec10.encode(output, getter10.apply(value))
                codec11.encode(output, getter11.apply(value))
                codec12.encode(output, getter12.apply(value))
                codec13.encode(output, getter13.apply(value))
                codec14.encode(output, getter14.apply(value))
            }
        }
    }
}