package net.thebrokenscript.brokencore.impl.debug.util

import com.google.gson.JsonElement
import com.google.gson.JsonIOException
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.MalformedJsonException
import java.io.IOException
import java.io.Reader
import java.io.StringReader

object StrictJsonParser {
    @Throws(JsonIOException::class, JsonSyntaxException::class)
    fun parse(reader: Reader): JsonElement {
        try {
            val jsonReader = JsonReader(reader)

            jsonReader.isLenient = false

            val element = JsonParser.parseReader(jsonReader)

            if (!element.isJsonNull && jsonReader.peek() !== JsonToken.END_DOCUMENT) {
                throw JsonSyntaxException("Did not consume the entire document.")
            } else {
                return element
            }
        } catch (e: MalformedJsonException) {
            throw JsonSyntaxException(e)
        } catch (e: NumberFormatException) {
            throw JsonSyntaxException(e)
        } catch (e: IOException) {
            throw JsonIOException(e)
        }
    }

    @Throws(JsonSyntaxException::class)
    fun parse(json: String): JsonElement = parse(StringReader(json))
}
