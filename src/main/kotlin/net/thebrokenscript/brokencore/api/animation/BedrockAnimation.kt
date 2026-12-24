package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonObject
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import kotlin.math.floor

@ExperimentalAnimationApi
data class BedrockAnimation(val length: Int, val loopType: Int, val bones: BedrockBoneKeyframeData?) {


    override fun toString() = "length=$length, loops=${loopType!=0}, keyframes=\n$bones"

    fun copy(): BedrockAnimation {
        return BedrockAnimation(length, loopType, bones?.copy())
    }

    fun apply(model: BedrockModel, tickDelta: Float, blendWith: BedrockAnimation?, blendWeight: Float) =
        model.forEachBone { boneName, bone ->
            bones?.apply(bone, boneName, tickDelta, blendWith, blendWeight)
    }

    fun stop() = bones?.stop()

    fun pause() = bones?.pause()

    fun play(fromBeginning: Boolean) = bones?.play(fromBeginning)

    fun tick() = bones?.tick()


    companion object {
        fun parse(obj: JsonObject): BedrockAnimation {

            val length = floor((obj.get("animation_length").asFloat * 20).toDouble()).toInt()
            var loopType = 0

            if (obj.has("loop")) {
                try {
                    if (obj.get("loop").asBoolean) {
                        loopType = 1 // loops
                    }
                } catch (_: Exception) {
                    loopType = 2 // stop at last frame
                }
            }

            var bones: BedrockBoneKeyframeData? = null

            if (obj.has("bones")) {
                bones = BedrockBoneKeyframeData.parse(obj.getAsJsonObject("bones"), loopType == 1)
            }

            return BedrockAnimation(length, loopType, bones)
        }
    }
}
