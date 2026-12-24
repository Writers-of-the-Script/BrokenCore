package net.thebrokenscript.brokencore.api.util.serde

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.*
import io.github.wasabithumb.jtoml.value.TomlValue
import io.github.wasabithumb.jtoml.value.array.TomlArray
import io.github.wasabithumb.jtoml.value.primitive.TomlPrimitive
import io.github.wasabithumb.jtoml.value.table.TomlTable
import java.util.*
import java.util.function.BiConsumer
import java.util.function.Consumer
import java.util.function.UnaryOperator
import java.util.stream.Stream
import java.util.stream.StreamSupport

class TomlOps(val compressed: Boolean) : DynamicOps<TomlValue> {
    companion object {
        @JvmField
        val INSTANCE = TomlOps(false)

        @JvmField
        val COMPRESSED = TomlOps(true)
    }

    override fun empty(): TomlValue = TomlNull
    override fun emptyMap(): TomlValue = TomlTable.create()
    override fun emptyList(): TomlValue = TomlArray.create()

    override fun <U> convertTo(outOps: DynamicOps<U>, input: TomlValue): U? {
        if (input is TomlTable) return convertMap(outOps, input)
        if (input is TomlArray) return convertList(outOps, input)
        if (input is TomlNull) return outOps.empty()

        val prim = input.asPrimitive()

        if (prim.isString) return outOps.createString(prim.asString())
        if (prim.isBoolean) return outOps.createBoolean(prim.asBoolean())

        if (prim.isInteger) {
            val value = prim.asLong()

            if (value.toByte().toLong() == value) return outOps.createByte(value.toByte())
            if (value.toShort().toLong() == value) return outOps.createShort(value.toShort())
            if (value.toInt().toLong() == value) return outOps.createInt(value.toInt())

            return outOps.createLong(value)
        }

        if (prim.isFloat) {
            val value = prim.asDouble()

            if (value.toFloat().toDouble() == value) return outOps.createFloat(value.toFloat())

            return outOps.createDouble(value)
        }

        return null
    }

    override fun getNumberValue(input: TomlValue): DataResult<Number> {
        if (input.isPrimitive) {
            val prim = input.asPrimitive()

            if (prim.isInteger) return DataResult.success(prim.asLong())
            if (prim.isFloat) return DataResult.success(prim.asDouble())

            if (compressed && prim.isString) {
                return try {
                    DataResult.success(Integer.parseInt(prim.asString()))
                } catch (ex: NumberFormatException) {
                    DataResult.error { "Not a number: $ex $input" }
                }
            }
        }

        return DataResult.error { "Not a number: $input" }
    }

    override fun createNumeric(i: Number): TomlValue = when (i) {
        is Byte -> TomlPrimitive.of(i.toInt())
        is Short -> TomlPrimitive.of(i.toInt())
        is Int -> TomlPrimitive.of(i)
        is Long -> TomlPrimitive.of(i)
        is Double -> TomlPrimitive.of(i)
        is Float -> TomlPrimitive.of(i)

        else -> throw TypeCastException("Number was not of a known type: $i (${i.javaClass.name})")
    }

    override fun getBooleanValue(input: TomlValue): DataResult<Boolean> {
        if (input.isPrimitive && input.asPrimitive().isBoolean) return DataResult.success(
            input.asPrimitive().asBoolean()
        )

        return DataResult.error { "Not a boolean: $input" }
    }

    override fun createBoolean(value: Boolean): TomlValue = TomlPrimitive.of(value)

    override fun getStringValue(input: TomlValue): DataResult<String> {
        if (input.isPrimitive) {
            val prim = input.asPrimitive()

            if (prim.isString) return DataResult.success(prim.asString())
            if (prim.isInteger && compressed) return DataResult.success(prim.asLong().toString())
            if (prim.isFloat && compressed) return DataResult.success(prim.asDouble().toString())
        }

        return DataResult.error { "Not a string: $input" }
    }

    override fun createString(value: String): TomlValue = TomlPrimitive.of(value)

    override fun mergeToList(list: TomlValue, value: TomlValue): DataResult<TomlValue> {
        if (list !is TomlArray && list != empty()) {
            return DataResult.error({ "mergeToList called with not a list: $list" }, list)
        }

        val result = TomlArray.create()

        if (list != empty()) result.addAll(list.asArray())
        result.add(value)

        return DataResult.success(result)
    }

    override fun mergeToList(list: TomlValue, values: List<TomlValue>): DataResult<TomlValue> {
        if (list !is TomlArray && list != empty()) {
            return DataResult.error({ "mergeToList called with not a list: $list" }, list)
        }

        if (values.isEmpty()) {
            return if (list == empty()) DataResult.success(emptyList()) else DataResult.success(list)
        }

        val result = TomlArray.create()

        if (list != empty()) result.addAll(list.asArray())
        values.forEach(result::add)

        return DataResult.success(result)
    }

    override fun mergeToMap(map: TomlValue, key: TomlValue, value: TomlValue): DataResult<TomlValue> {
        if (map !is TomlTable && map != empty()) {
            return DataResult.error({ "mergeToMap called with not a map: $map" }, map)
        }

        if (key !is TomlPrimitive || (!key.isString && !compressed)) {
            return DataResult.error({ "key is not a string: $key" }, map)
        }

        val output = TomlTable.create()

        if (map != empty()) {
            map.asTable().entries().forEach {
                output.put(it.key(), it.value())
            }
        }

        output.put(key.asString(), value)

        return DataResult.success(output)
    }

    override fun mergeToMap(map: TomlValue, values: MapLike<TomlValue>): DataResult<TomlValue> {
        if (map !is TomlTable && map != empty()) {
            return DataResult.error({ "mergeToMap called with not a map: $map" }, map)
        }

        val valuesIterator = values.entries().iterator()

        if (!valuesIterator.hasNext()) {
            return if (map == empty()) DataResult.success(emptyMap()) else DataResult.success(map)
        }

        val output = TomlTable.create()

        if (map != empty()) {
            map.asTable().entries().forEach {
                output.put(it.key(), it.value())
            }
        }

        val missed = arrayListOf<TomlValue>()

        valuesIterator.forEachRemaining {
            val key = it.first

            if (key !is TomlPrimitive || (!key.isString && !compressed)) {
                missed.add(key)
                return@forEachRemaining
            }

            output.put(key.asString(), it.second)
        }

        if (missed.isNotEmpty()) {
            return DataResult.error({ "some keys are not strings: $missed" }, output)
        }

        return DataResult.success(output)
    }

    override fun getMapValues(input: TomlValue): DataResult<Stream<Pair<TomlValue, TomlValue?>>> {
        if (input !is TomlTable) return DataResult.error { "Not a TOML table: $input" }

        return DataResult.success(input.entries().stream().map {
            Pair.of(TomlPrimitive.of(it.key().toString()), if (it.value() is TomlNull) null else it.value())
        })
    }

    override fun getMapEntries(input: TomlValue): DataResult<Consumer<BiConsumer<TomlValue, TomlValue?>>> {
        if (input !is TomlTable) return DataResult.error { "Not a TOML table: $input" }

        return DataResult.success(Consumer {
            for (entry in input.entries()) {
                it.accept(createString(entry.key().toString()), if (entry.value() is TomlNull) null else entry.value())
            }
        })
    }

    override fun getMap(input: TomlValue): DataResult<MapLike<TomlValue>> {
        if (input !is TomlTable) return DataResult.error { "Not a TOML table: $input" }

        return DataResult.success(object : MapLike<TomlValue> {
            override fun get(key: TomlValue): TomlValue? {
                if (!key.isPrimitive) return null

                val value = input.get(key.asPrimitive().asString())

                return if (value is TomlNull) null else value
            }

            override fun get(key: String): TomlValue? {
                val value = input.get(key)

                return if (value is TomlNull) null else value
            }

            override fun entries(): Stream<Pair<TomlValue, TomlValue?>> = input.entries().stream().map {
                Pair.of(TomlPrimitive.of(it.key().toString()), it.value())
            }

            override fun toString() = "MapLike[$input]"
        })
    }

    override fun createMap(map: Stream<Pair<TomlValue, TomlValue>>): TomlValue {
        val result = TomlTable.create()

        map.forEach {
            result.put(if (it.first.isPrimitive) it.first.asPrimitive().asString() else it.toString(), it.second)
        }

        return result
    }

    override fun getStream(input: TomlValue): DataResult<Stream<TomlValue?>> {
        if (input is TomlArray) {
            return DataResult.success(
                StreamSupport.stream(input.spliterator(), false).map { if (it is TomlNull) null else it })
        }

        return DataResult.error { "Not a TOML array: $input" }
    }

    override fun getList(input: TomlValue): DataResult<Consumer<Consumer<TomlValue?>>> {
        if (input is TomlArray) {
            return DataResult.success(Consumer {
                for (value in input) {
                    it.accept(if (value is TomlNull) null else value)
                }
            })
        }

        return DataResult.error { "Not a TOML array: $input" }
    }

    override fun createList(input: Stream<TomlValue>): TomlValue {
        val result = TomlArray.create()

        input.forEach(result::add)

        return result
    }

    override fun remove(input: TomlValue, key: String): TomlValue {
        if (input is TomlTable) {
            val result = TomlTable.create()

            input
                .entries()
                .filter { !Objects.equals(it.key().toString(), key) }
                .forEach { result.put(it.key(), it.value()) }

            return result
        }

        return input
    }

    override fun toString() = "TOML"
    override fun listBuilder(): ListBuilder<TomlValue> = ArrayBuilder()

    private class ArrayBuilder : ListBuilder<TomlValue> {
        private var builder = DataResult.success(TomlArray.create(), Lifecycle.stable())

        override fun ops(): DynamicOps<TomlValue> = INSTANCE

        override fun add(value: TomlValue): ListBuilder<TomlValue> = apply {
            builder = builder.map {
                it.apply {
                    it.add(value)
                }
            }
        }

        override fun add(value: DataResult<TomlValue>): ListBuilder<TomlValue> = apply {
            builder = builder.apply2stable({ b, el ->
                b.apply {
                    b.add(el)
                }
            }, value)
        }

        override fun withErrorsFrom(result: DataResult<*>): ListBuilder<TomlValue> = apply {
            builder = builder.flatMap { result.map { _ -> it } }
        }

        override fun mapError(onError: UnaryOperator<String>): ListBuilder<TomlValue> = apply {
            builder = builder.mapError(onError)
        }

        override fun build(prefix: TomlValue): DataResult<TomlValue> {
            val result = builder.flatMap { b ->
                if (prefix !is TomlArray && prefix != ops().empty()) {
                    return@flatMap DataResult.error({ "Cannot append a list to not a list: $prefix" }, prefix)
                }

                val array = TomlArray.create()

                if (prefix != ops().empty()) {
                    array.addAll(prefix.asArray())
                }

                array.addAll(b)

                return@flatMap DataResult.success(array, Lifecycle.stable())
            }

            builder = DataResult.success(TomlArray.create(), Lifecycle.stable())

            return result
        }
    }

    override fun compressMaps() = compressed
    override fun mapBuilder(): RecordBuilder<TomlValue> = TomlRecordBuilder()

    private inner class TomlRecordBuilder : RecordBuilder.AbstractStringBuilder<TomlValue, TomlTable>(this@TomlOps) {
        override fun initBuilder(): TomlTable = TomlTable.create()

        override fun append(key: String, value: TomlValue, builder: TomlTable): TomlTable = builder.apply {
            put(key, value)
        }

        override fun build(builder: TomlTable, prefix: TomlValue?): DataResult<TomlValue> {
            if (prefix == null || prefix is TomlNull) return DataResult.success(builder)

            if (prefix is TomlTable) {
                val result = TomlTable.create()

                for (entry in prefix.entries()) {
                    result.put(entry.key(), entry.value())
                }

                for (entry in builder.entries()) {
                    result.put(entry.key(), entry.value())
                }

                return DataResult.success(result)
            }

            return DataResult.error({ "mergeToMap called with not a map: $prefix" }, prefix)
        }
    }
}