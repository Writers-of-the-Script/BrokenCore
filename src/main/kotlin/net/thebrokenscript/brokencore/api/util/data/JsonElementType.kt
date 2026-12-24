package net.thebrokenscript.brokencore.api.util.data

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

enum class JsonElementType(private val type: Class<*>, private val getter: JsonElement.() -> Any?) {
    BOOL(Boolean::class.java, {
        if (isJsonPrimitive && asJsonPrimitive.isBoolean) asBoolean
        else asNumber.toLong() != 0L
    }),
    BYTE(Byte::class.java, {if (isJsonPrimitive && asJsonPrimitive.isNumber) asByte else null}),
    SHORT(Short::class.java, {if (isJsonPrimitive && asJsonPrimitive.isNumber) asShort else null}),
    INT(Int::class.java, {if (isJsonPrimitive && asJsonPrimitive.isNumber) asInt else null}),
    LONG(Long::class.java, {if (isJsonPrimitive && asJsonPrimitive.isNumber) asLong else null}),
    FLOAT(Float::class.java, {if (isJsonPrimitive && asJsonPrimitive.isNumber) asFloat else null}),
    DOUBLE(Double::class.java, {if (isJsonPrimitive && asJsonPrimitive.isNumber) asByte else null}),
    JSON_ARRAY(JsonArray::class.java, {if (isJsonArray) asJsonArray else null}),
    JSON_OBJECT(JsonObject::class.java, {if (isJsonObject) asJsonObject else null});

    @Suppress("UNCHECKED_CAST")
    fun <T> get(element: JsonElement): T? {
        val v = getter(element) ?: return null
        return if (type.isAssignableFrom(v::class.java)) return v as T
        else null
    }



}