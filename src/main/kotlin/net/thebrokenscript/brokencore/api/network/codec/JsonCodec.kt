package net.thebrokenscript.brokencore.api.network.codec

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import net.minecraft.nbt.ByteTag
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.FloatTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.LongTag
import net.minecraft.nbt.ShortTag
import net.minecraft.nbt.StringTag

object JsonCodec : Codec<JsonObject> {

    private fun recurseArray(jsonArray: JsonArray): ListTag {
        val tag = ListTag()
        jsonArray.forEach {
            when(it) {
                is JsonPrimitive -> {
                    if (it.isNumber) {
                        when(val n = it.asNumber) {
                            is Byte -> tag.add(IntTag.valueOf(n.toInt()))
                            is Short -> tag.add(IntTag.valueOf(n.toInt()))
                            is Int -> tag.add(IntTag.valueOf(n))
                            is Long -> tag.add(LongTag.valueOf(n))
                            is Float -> tag.add(FloatTag.valueOf(n))
                            is Double -> tag.add(DoubleTag.valueOf(n))
                        }
                    } else if (it.isString)
                        tag.add(StringTag.valueOf(it.asString))
                    else if (it.isBoolean) tag.add(ByteTag.valueOf(it.asBoolean))
                }
                is JsonArray -> tag.add(recurseArray(it))
                is JsonObject -> tag.add(recurseObject(it))
            }
        }
        return tag
    }
    fun recurseObject(jsonObject: JsonObject): CompoundTag {
        val tag = CompoundTag()
        for (key in jsonObject.keySet()) {
            when(val it = jsonObject[key]) {
                is JsonPrimitive -> {
                    if (it.isNumber) {
                        when(val n = it.asNumber) {
                            is Byte -> tag.put(key, ByteTag.valueOf(n))
                            is Short -> tag.put(key, IntTag.valueOf(n.toInt()))
                            is Int -> tag.put(key, IntTag.valueOf(n))
                            is Long -> tag.put(key, LongTag.valueOf(n))
                            is Float -> tag.put(key, FloatTag.valueOf(n))
                            is Double -> tag.put(key, DoubleTag.valueOf(n))
                        }
                    } else if (it.isString) tag.put(key, StringTag.valueOf(it.asString))
                    else if (it.isBoolean) tag.put(key, ByteTag.valueOf(it.asBoolean))
                }
                is JsonArray -> tag.put(key, recurseArray(it))
                is JsonObject -> tag.put(key, recurseObject(it))
            }
        }
        return tag
    }
    private fun recurseArray(tag: ListTag): JsonArray {
        val json = JsonArray()
        tag.forEach {
            when(it) {
                is ShortTag -> json.add(it.asInt)
                is IntTag -> json.add(it.asInt)
                is LongTag -> json.add(it.asLong)
                is FloatTag -> json.add(it.asFloat)
                is DoubleTag -> json.add(it.asDouble)
                is StringTag -> json.add(it.asString)
                is ByteTag -> json.add(it.asInt)
                is ListTag -> json.add(recurseArray(it))
                is CompoundTag -> json.add(recurseObject(it))
            }
        }
        return json
    }
    private fun recurseObject(tag: CompoundTag): JsonObject {
        val json = JsonObject()
        for (key in tag.allKeys) {
            when(val it = tag[key]) {
                is IntTag -> json.add(key, JsonPrimitive(it.asInt))
                is ShortTag -> json.add(key, JsonPrimitive(it.asInt))
                is LongTag -> json.add(key, JsonPrimitive(it.asLong))
                is FloatTag -> json.add(key, JsonPrimitive(it.asFloat))
                is DoubleTag -> json.add(key, JsonPrimitive(it.asDouble))
                is StringTag -> json.add(key, JsonPrimitive(it.asString))
                is ByteTag -> json.add(key, JsonPrimitive(it.asInt))
                is ListTag -> json.add(key, recurseArray(it))
                is CompoundTag -> json.add(key, recurseObject(it))
            }
        }
        return json
    }


    override fun <T> encode(
        input: JsonObject,
        ops: DynamicOps<T>,
        prefix: T
    ): DataResult<T> = CompoundTag.CODEC.encode(recurseObject(input), ops, prefix)

    override fun <T : Any> decode(
        ops: DynamicOps<T>,
        input: T
    ): DataResult<Pair<JsonObject, T>> {
        val result = CompoundTag.CODEC.decode(ops, input).orThrow
        return DataResult.success(Pair(recurseObject(result.first), result.second))
    }

}