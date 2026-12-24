package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi

@Suppress("unused")
@ExperimentalAnimationApi
class BedrockAnimationLibrary(private val libMap: HashMap<String, BedrockAnimation>, val name: ResourceLocation?) {
    var isOutdated: Boolean = false
        private set

    fun outdate() {
        this.isOutdated = true
    }

    fun getAnim(name: String?): BedrockAnimation? {
        return libMap.getOrDefault(name, null)
    }

    override fun toString(): String {
        val builder = StringBuilder()
        libMap.forEach { (string, animation) ->
            builder.append("key: $string, animation: $animation\n")
        }
        return builder.toString()
    }

    companion object {
        fun parse(obj: JsonObject, name: ResourceLocation): BedrockAnimationLibrary {
            val libMap = HashMap<String, BedrockAnimation>()
            val animations = obj.get("animations").getAsJsonObject()
            for (key in animations.keySet()) {
                val anim = animations.get(key).getAsJsonObject()
                libMap[key] = BedrockAnimation.parse(anim)
            }

            return BedrockAnimationLibrary(libMap, name)
        }

    }

    fun copy(): BedrockAnimationLibrary {
        return BedrockAnimationLibrary(run {
            val map = hashMapOf<String, BedrockAnimation>()
            libMap.forEach { (string, animation) ->
                map[string] = animation.copy()
            }
            map
        }, name)
    }

    operator fun get(string: String) : BedrockAnimation? {
        return libMap[string]
    }

}
