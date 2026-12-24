@file:JvmName("CodecUtil")

package net.thebrokenscript.brokencore.api.dsl

import com.mojang.serialization.*
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag

fun <T, A> Encoder<A>.tryEncode(ops: DynamicOps<T>, data: A): T? = encodeStart(ops, data).result().orElse(null)
fun <T, A> Decoder<A>.tryDecode(ops: DynamicOps<T>, data: T): A? = decode(ops, data).result().orElse(null)?.first

fun <T, A> MapEncoder<A>.tryEncode(ops: DynamicOps<T>, data: A): T? = encoder().tryEncode(ops, data)
fun <T, A> MapDecoder<A>.tryDecode(ops: DynamicOps<T>, data: T): A? = decoder().tryDecode(ops, data)

fun <T, A> Encoder<A>.encodeOrThrow(ops: DynamicOps<T>, data: A): T = encodeStart(ops, data).orThrow
fun <T, A> Decoder<A>.decodeOrThrow(ops: DynamicOps<T>, data: T): A = decode(ops, data).orThrow.first

fun <T, A> MapEncoder<A>.encodeOrThrow(ops: DynamicOps<T>, data: A): T = encoder().encodeOrThrow(ops, data)
fun <T, A> MapDecoder<A>.decodeOrThrow(ops: DynamicOps<T>, data: T): A = decoder().decodeOrThrow(ops, data)

fun <A> Encoder<A>.tryEncodeNbt(data: A): Tag? = tryEncode(NbtOps.INSTANCE, data)
fun <A> Decoder<A>.tryDecodeNbt(data: Tag): A? = tryDecode(NbtOps.INSTANCE, data)

fun <A> MapEncoder<A>.tryEncodeNbt(data: A): Tag? = tryEncode(NbtOps.INSTANCE, data)
fun <A> MapDecoder<A>.tryDecodeNbt(data: Tag): A? = tryDecode(NbtOps.INSTANCE, data)

fun <A> Encoder<A>.encodeNbtOrThrow(data: A): Tag = encodeOrThrow(NbtOps.INSTANCE, data)
fun <A> Decoder<A>.decodeNbtOrThrow(data: Tag): A = decodeOrThrow(NbtOps.INSTANCE, data)

fun <A> MapEncoder<A>.encodeNbtOrThrow(data: A): Tag = encodeOrThrow(NbtOps.INSTANCE, data)
fun <A> MapDecoder<A>.decodeNbtOrThrow(data: Tag): A = decodeOrThrow(NbtOps.INSTANCE, data)

