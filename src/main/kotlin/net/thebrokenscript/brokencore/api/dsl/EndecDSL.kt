@file:JvmName("EndecUtil")

package net.thebrokenscript.brokencore.api.dsl

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import io.wispforest.endec.Deserializer
import io.wispforest.endec.Endec
import io.wispforest.endec.Serializer
import io.wispforest.endec.format.gson.GsonDeserializer
import io.wispforest.endec.format.gson.GsonDeserializer.of
import io.wispforest.endec.format.gson.GsonSerializer
import io.wispforest.endec.format.gson.GsonSerializer.of
import io.wispforest.endec.impl.StructField
import io.wispforest.owo.serialization.format.nbt.NbtDeserializer
import io.wispforest.owo.serialization.format.nbt.NbtDeserializer.of
import io.wispforest.owo.serialization.format.nbt.NbtSerializer
import io.wispforest.owo.serialization.format.nbt.NbtSerializer.of
import net.minecraft.nbt.Tag
import java.util.function.Function
import java.util.function.Supplier

fun <S, T> Endec<T>.nullableFieldOf(name: String, getter: (S) -> T?): StructField<S, T?> =
    optionalFieldOf(name, getter) { null }

fun <T, A> Endec<A>.tryEncode(ops: Supplier<Serializer<T>>, data: A): T? = try {
    encodeFully(ops, data)
} catch (_: Exception) {
    null
}

fun <T, A> Endec<A>.tryDecode(ops: Function<T, Deserializer<T>>, data: T): A? = try {
    decodeFully(ops, data)
} catch (_: Exception) {
    null
}

fun <T, A> Endec<A>.encodeOrThrow(ops: Supplier<Serializer<T>>, data: A): T = encodeFully(ops, data)
fun <T, A> Endec<A>.decodeOrThrow(ops: Function<T, Deserializer<T>>, data: T): A = decodeFully(ops, data)

fun <A> Endec<A>.tryEncodeNbt(data: A): Tag? = tryEncode(NbtSerializer::of, data)
fun <A> Endec<A>.tryDecodeNbt(data: Tag): A? = tryDecode(NbtDeserializer::of, data)

fun <A> Endec<A>.encodeNbtOrThrow(data: A): Tag = encodeOrThrow(NbtSerializer::of, data)
fun <A> Endec<A>.decodeNbtOrThrow(data: Tag): A = decodeOrThrow(NbtDeserializer::of, data)

fun <A> Endec<A>.tryEncodeJson(data: A): JsonElement? = tryEncode(GsonSerializer::of, data)
fun <A> Endec<A>.tryDecodeJson(data: JsonElement): A? = tryDecode(GsonDeserializer::of, data)

fun <A> Endec<A>.encodeJsonOrThrow(data: A): JsonElement = encodeOrThrow(GsonSerializer::of, data)
fun <A> Endec<A>.decodeJsonOrThrow(data: JsonElement): A = decodeOrThrow(GsonDeserializer::of, data)

fun <A> Endec<A>.tryEncodeJsonString(data: A): String? = tryEncodeJson(data)?.let(Gson()::toJson)
fun <A> Endec<A>.tryDecodeJsonString(data: String): A? = tryDecodeJson(JsonParser.parseString(data))

fun <A> Endec<A>.encodeJsonStringOrThrow(data: A): String = Gson().toJson(encodeJsonOrThrow(data))
fun <A> Endec<A>.decodeJsonStringOrThrow(data: String): A = decodeJsonOrThrow(JsonParser.parseString(data))
