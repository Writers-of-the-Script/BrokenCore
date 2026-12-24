package net.thebrokenscript.brokencore.api.responses

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.network.codec.JsonWrapperCodec
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

class DataChatResponse : ChatResponse {
    override val triggers: List<String>
    override val regexTriggers: List<Pair<Boolean, Regex>>
    private val condParams: HashMap<ResourceLocation, MutableList<JsonObject>>
    private val actionParams: HashMap<ResourceLocation, MutableList<JsonObject>>
    private val actions = HashMap<ResourceLocation, ChatResponseAction>()
    private val conditions = HashMap<ResourceLocation, ChatResponseCondition>()
    private var initialized = false

    internal constructor(json: JsonObject) {
        val jsonTriggers = if (json.has("triggers")) json["triggers"].asJsonArray else throw JsonParseException("Responses must have triggers")
        val parsedTriggers = parseTriggers(jsonTriggers)
        this.triggers = parsedTriggers.second
        this.regexTriggers = parsedTriggers.first
        this.condParams = readParams(json, "conditions")
        this.actionParams = readParams(json, "actions")
    }

    override fun shouldExecute(level: ServerLevel, sender: ServerPlayer): Boolean {
        if (!initialized) {
            for ((location, _) in condParams)
                conditions[location] = BCRegistries.CHAT_RESPONSE_CONDITION[location]
                    ?: throw NullPointerException("Unknown chat response condition $location")
            for ((location, _) in actionParams)
                actions[location] = BCRegistries.CHAT_RESPONSE_ACTION[location]
                    ?: throw NullPointerException("Unknown chat response action $location")
            initialized = true
        }
        for ((location, condition) in conditions)
            for (param in condParams[location]!!)
                if (!condition.check(sender, param)) return false
        last = this
        return true
    }


    fun run(level: ServerLevel, sender: ServerPlayer) {
        if (!initialized) {
            for ((location, _) in condParams)
                conditions[location] = BCRegistries.CHAT_RESPONSE_CONDITION[location]
                    ?: throw NullPointerException("Unknown chat response condition $location")
            for ((location, _) in actionParams)
                actions[location] = BCRegistries.CHAT_RESPONSE_ACTION[location]
                    ?: throw NullPointerException("Unknown chat response action $location")
            initialized = true
        }
        try {
            for ((location, action) in actions)
                for (param in actionParams[location]!!)
                    action.execute(sender, param)
            super.respond(level, sender)
        } catch (e: Exception) {
            sender.sendSystemMessage(Component.literal("Failed to execute response with error: ${e.message}"))
            e.printStackTrace()
        }
    }
    override fun getDelay(level: ServerLevel, sender: ServerPlayer) = 1L
    @ForceRuntimeInit
    companion object {
        @JvmSynthetic internal var last: DataChatResponse? = null

        val CODEC = JsonWrapperCodec({
            val json = JsonObject()
            json.add("triggers", JsonArray().apply {
                it.triggers.forEach { trigger ->
                    add(trigger)
                }
                it.regexTriggers.forEach { (bool, regex) ->
                    val prefix = if (bool) "regex!:" else "regex:"
                    add("$prefix${regex.pattern}")
                }
            })
            if (it.actionParams.isNotEmpty()) json.add("actions", JsonArray().apply {
                it.actionParams.values.forEach { list ->
                    list.forEach { obj ->
                        add(obj)
                    }
                }
            })
            if (it.condParams.isNotEmpty()) json.add("conditions", JsonArray().apply {
                it.condParams.values.forEach { list ->
                    list.forEach { obj ->
                        add(obj)
                    }
                }
            })
            json
        }) {
            DataChatResponse(it) }
        @Suppress("UNCHECKED_CAST")
        private fun parseTriggers(jsonArray: JsonArray): Pair<List<Pair<Boolean, Regex>>, List<String>> {
            val regex = mutableListOf<Pair<Boolean, Regex>>()
            val strings = mutableListOf<String>()
            fun parseString(string: String) = if (string.startsWith("regex:")) false to Regex(string.replaceFirst("regex:", ""))
            else if (string.startsWith("regex!:")) true to Regex(string.replaceFirst("regex:", ""))
            else false to string
            jsonArray.forEach {
                if (it.isJsonPrimitive) {
                    val result = parseString(it.asString)
                    if (result.second is Regex) regex.add(result as Pair<Boolean, Regex>)
                    else strings.add(result.second as String)

                } else throw JsonParseException("Triggers must be an array of strings.")
            }
            return regex.toList() to strings.toList()
        }

        private fun readParams(json: JsonObject, name: String): HashMap<ResourceLocation, MutableList<JsonObject>> {
            val map = hashMapOf<ResourceLocation, MutableList<JsonObject>>()
            fun readObj(elem: JsonObject): Pair<ResourceLocation, JsonObject> {
                var currentParams: JsonObject? = null
                var currentLocation: String? = null
                elem.keySet().forEach {

                    if (it == "name") {
                        val elem = elem[it]
                        if (elem.isJsonPrimitive && elem.asJsonPrimitive.isString)
                            currentLocation = elem.asString
                        else throw JsonParseException("Name must be a valid resource location")
                    }
                    if (it == "params") {
                        val elem = elem["params"]
                        if (elem.isJsonObject) currentParams = elem.asJsonObject
                    }
                }
                if (currentLocation == null) throw JsonParseException("Name is missing")
                if (currentParams == null) throw JsonParseException("Params are missing")
                val loc = ResourceLocation.tryParse(currentLocation) ?: throw JsonParseException("Resource location is not valid '$currentLocation'")
                return loc to currentParams
            }

            if (json.has(name)) {
                val elem = json[name]
                if (elem.isJsonArray) elem.asJsonArray.forEach { elem ->
                    val result = readObj(elem.asJsonObject)
                    if (!map.containsKey(result.first))
                        map[result.first] = mutableListOf(result.second)
                    else map[result.first]!!.add(result.second)
                }
                if (elem.isJsonObject) {
                    val result = readObj(elem.asJsonObject)
                    return hashMapOf(result.first to mutableListOf(result.second))
                }
            }
            return map
        }
    }
}