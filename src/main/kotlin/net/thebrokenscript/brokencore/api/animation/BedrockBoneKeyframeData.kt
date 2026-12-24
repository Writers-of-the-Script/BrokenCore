package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.thebrokenscript.brokencore.api.animation.BedrockModel.BedrockBonePart
import net.thebrokenscript.brokencore.api.animation.value_animation.Easing
import net.thebrokenscript.brokencore.api.animation.value_animation.MultiVarAnimation
import net.thebrokenscript.brokencore.api.animation.value_animation.VarAnimation
import net.thebrokenscript.brokencore.api.animation.value_animation.interpolator.Vector3fInterpolator
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import org.joml.Vector3f
import kotlin.math.floor

@ExperimentalAnimationApi
data class BedrockBoneKeyframeData(val keyframeData: HashMap<String, MultiVarAnimation>) {
    override fun toString(): String {
        val builder = StringBuilder()
        keyframeData.forEach { (k: String?, v: MultiVarAnimation?) ->
            builder.append(k).append(":").append(v).append("\n")
        }
        return builder.toString()
    }

    fun copy(): BedrockBoneKeyframeData {
        return BedrockBoneKeyframeData(
            run {
                val map = hashMapOf<String, MultiVarAnimation>()
                keyframeData.forEach { (string, animation) ->
                    map[string] = animation.copy()
                }
                map
            }
        )
    }

    fun apply(bonePart: BedrockBonePart, name: String, tickDelta: Float, blendWith: BedrockAnimation?, blendWeight: Float) {
        val dataA : MultiVarAnimation = keyframeData[name] ?: return
        val dataB : MultiVarAnimation? =
            if (blendWith != null)
                if (blendWith.bones != null)
                    blendWith.bones.keyframeData[name]
                else null
            else null

        val data = if (dataB != null) dataA.blend(blendWeight, tickDelta, dataB, Easing.LINEAR)
        else dataA.get(tickDelta)
        val pos: Any? = data["p"]
        val rot: Any? = data["r"]
        val scale: Any? = data["s"]

        val transform = BedrockTransform(
            pos as? Vector3f ?: Vector3f(0f),
            scale as? Vector3f ?: Vector3f(1f),
            rot as? Vector3f ?: Vector3f(0f),
            Vector3f(0f)
        )
        bonePart.part.resetPose()
        bonePart.part.loadPose(transform.toModelTransform())
    }

    fun pause() {
        for (varAnimation in keyframeData.values) {
            varAnimation.pause()
        }
    }

    fun stop() {
        for (varAnimation in keyframeData.values) {
            varAnimation.stop()
        }
    }

    fun play(fromStart: Boolean) {
        for (varAnimation in keyframeData.values) {
            varAnimation.play(fromStart)
        }
    }

    fun tick() {
        for (varAnimation in keyframeData.values) {
            varAnimation.tick()
        }
    }

    companion object {
        fun parse(obj: JsonObject, loops: Boolean): BedrockBoneKeyframeData {
            val keyframeData = HashMap<String, MultiVarAnimation>()

            for (key in obj.keySet()) {
                val bone = obj.get(key).getAsJsonObject()
                val posObj = bone.get("position")
                val rotObj = bone.get("rotation")
                val scaleObj = bone.get("scale")
                val pos = parseData(posObj, true)
                val rot = parseData(rotObj, false)
                val scale = parseData(scaleObj, true)
                keyframeData[key] =
                    MultiVarAnimation.Builder.create().add("p", pos).add("r", rot).add("s", scale).build(loops)
            }

            return BedrockBoneKeyframeData(keyframeData)
        }

        @Suppress("UNCHECKED_CAST")
        private fun parseData(elem: JsonElement?, rescale: Boolean): VarAnimation<Vector3f> {
            val anim = VarAnimation<Vector3f>(true)
            var lastVal: Vector3f?
            val scalar = if (rescale) 16f else 1f

            if (elem is JsonObject) {
                for (key in elem.keySet()) {
                    val element = elem.get(key)
                    val v: JsonElement

                    val time = if (key == "vector") 0f else key.toFloat()
                    val arr = FloatArray(3)
                    val easing: Easing
                    if (element is JsonObject) {
                        val easingObj = element.get("easing") ?: element.get("lerp_mode")
                        v = run {
                            val a = (element.get("post") ?: element.get("vector"))
                            if (a is JsonObject && a.has("vector")) a.get("vector")
                            else a
                        }
                        easing = if (easingObj == null && elem.has("post") && elem.has("pre")) {
                            Easing.STEP
                        } else {
                            if (easingObj?.isJsonPrimitive ?: false)
                                Easing.easingFromString(easingObj.asString)
                            else Easing.LINEAR
                        }

                    } else {
                        v = element.getAsJsonArray()

                        easing = Easing.LINEAR
                    }
                    v as JsonArray
                    for (i in 0..2) {
                        try {
                            val v = v.get(i).asFloat / scalar
                            arr[i] = v
                        } catch (e: Exception) {
                            throw RuntimeException(e)
                        }
                    }
                    val interpolator = Vector3fInterpolator(easing)
                    lastVal = Vector3f(arr[0], arr[1], arr[2])
                    anim.key(floor((time * 20).toDouble()).toInt(), interpolator, lastVal)
                }
            }

            if (elem is JsonArray) {
                val arr = FloatArray(3)

                for (i in 0..2) {
                    try {
                        val v = elem.get(i).asFloat / scalar
                        arr[i] = v
                    } catch (e: Exception) { // ew
                        throw RuntimeException(e)
                    }
                }
                val interpolator = Vector3fInterpolator(Easing.LINEAR)
                lastVal = Vector3f(arr[0], arr[1], arr[2])
                anim.key(0, interpolator, lastVal)
            }
            //   if (!anim.hasKeyAtTime(length)) anim.key(length, lastInterp, lastVal);
            return anim
        }
    }
}
