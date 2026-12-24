package net.thebrokenscript.brokencore.api.animation.value_animation

import net.thebrokenscript.brokencore.api.animation.value_animation.interpolator.Interpolator
import java.util.function.Consumer
import kotlin.math.max


@Suppress("unused")
class MultiVarAnimation private constructor(
    private val loops: Boolean, private val animations: HashMap<String, VarAnimation<*>>, private val length: Int
) {
    var time: Int = 0
        private set
    var isPlaying: Boolean = false
        private set

    fun tick() {
        for (animation in animations.values) {
            if (animation.isPlaying()) {
                animation.tick()
            }
        }
        if (loops && time >= length) {
            time = 0
            for (animation in animations.values) {
                animation.play(true)
            }
        }
        if (loops) time = (time + 1) % (length + 1)
        else if (time < length) time += 1
    }

    fun copy(): MultiVarAnimation {
        return MultiVarAnimation(loops, run {
            val map = hashMapOf<String, VarAnimation<*>>()
            for ((key, value) in animations) {
                map[key] = value.copy()
            }
            map
        }, length)
    }

    override fun toString(): String {
        val builder = StringBuilder()
        animations.forEach { (string, animation) ->
            builder.append("name:$string, keyframes:\n$animation")
        }
        return builder.toString()
    }

    fun pause() {
        this.isPlaying = false
    }

    @JvmOverloads
    fun stop(notify: Boolean = false) {
        for (animation in animations.values) {
            animation.stop(true)
        }
        this.isPlaying = false
        time = 0
    }

    @JvmOverloads
    fun play(fromStart: Boolean = false, notify: Boolean = false) {
        if (fromStart) time = 0
        for (animation in animations.values) animation.play(fromStart, notify)
        this.isPlaying = true
    }

    fun blend(blendWeight: Float, animation: MultiVarAnimation, easing: Easing): HashMap<String, *> {
        return blend(blendWeight, 0f, animation, easing)
    }

    fun blend(blendWeight: Float, animation: MultiVarAnimation): HashMap<String, *> {
        return blend(blendWeight, 0f, animation, Easing.LINEAR)
    }

    @Suppress("UNCHECKED_CAST")
    @JvmOverloads
    fun blend(
        blendWeight: Float, frameDelta: Float, animation: MultiVarAnimation, blendEasing: Easing = Easing.LINEAR
    ): HashMap<String, *> {
        val map = hashMapOf<String, Any?>()

        for (key in animations.keys) {
            val anim = animation.animations[key]

            if (anim is VarAnimation<*>) {
                map[key] = (animations[key] as VarAnimation<Any>).blend(anim as VarAnimation<Any>, blendWeight)
            } else {
                map[key] = animations[key]!!.get(frameDelta)
            }
        }

        return map
    }

    val progress: HashMap<String?, Float?>
        get() {
            val map = java.util.HashMap<String?, Float?>()
            for (key in animations.keys) {
                map[key] = animations[key]!!.currentKeyframeProgress
            }
            return map
        }

    val currentLengths: HashMap<String?, Int?>
        get() {
            val map = java.util.HashMap<String?, Int?>()
            for (key in animations.keys) {
                map[key] = animations[key]!!.getKeyframeLength()
            }
            return map
        }

    val keyValues: HashMap<String, *>
        get() {
            val map = hashMapOf<String, List<*>>()
            for (key in animations.keys) {
                map[key] = animations[key]!!.values
            }
            return map
        }

    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: String): VarAnimation<T>? {
        return animations[key] as VarAnimation<T>?
    }

    val currentKeyframes: HashMap<String, Int>
        get() {
            val map = HashMap<String, Int>()
            for (key in animations.keys) {
                map[key] = animations[key]!!.getKeyframe()
            }
            return map
        }
    val keyTimes: HashMap<String, List<Int>>
        get() {
            val map = HashMap<String, List<Int>>()
            for (key in animations.keys) {
                map[key] = animations[key]!!.keyTimes
            }
            return map
        }
    val currentTimes: HashMap<String, Int>
        get() {
            val map = HashMap<String, Int>()
            for (key in animations.keys) {
                map[key] = animations[key]!!.time
            }
            return map
        }

    @Suppress("UNCHECKED_CAST")
    fun <T> get(frameDelta: Float, key: String): T? {
        return animations[key]?.get(frameDelta) as T?
    }

    @JvmOverloads
    fun get(frameDelta: Float = 0f): java.util.HashMap<String?, *> {
        val map = java.util.HashMap<String?, Any?>()

        for (key in animations.keys) map[key] = animations[key]!!.get(frameDelta)
        return map
    }

    fun forEachAnimation(consumer: Consumer<in VarAnimation<*>?>?) {
        animations.values.forEach(consumer)
    }

    class Builder private constructor() {
        private val animations = HashMap<String, VarAnimation<*>>()
        private var currentAnimation: SubBuilder<*>? = null
        private var currentKey: String? = null
        private var currentLength = 0

        fun build(loops: Boolean): MultiVarAnimation {
            if (currentAnimation != null) addInternal(currentAnimation!!.animation)
            return MultiVarAnimation(loops, animations, currentLength)
        }

        fun next(key: String): Builder {
            addInternal(currentAnimation!!.animation)
            this.currentKey = key
            return this
        }

        @Suppress("UNCHECKED_CAST")
        fun <T> key(time: Int, value: T, interpolator: Interpolator<T>): Builder {
            if (currentAnimation == null) {
                currentAnimation = SubBuilder(VarAnimation<T>(false))
            }

            (currentAnimation as SubBuilder<T>).key(value, time, interpolator)

            return this
        }


        fun add(key: String, animation: VarAnimation<*>): Builder {
            currentLength = max(animation.length, currentLength)
            animations[key] = animation
            return this
        }

        private fun addInternal(animation: VarAnimation<*>) {
            animations[currentKey!!] = animation
            currentAnimation = null
        }

        private class SubBuilder<T>(val animation: VarAnimation<T>) {
            fun key(value: T, time: Int, interpolator: Interpolator<T>) {
                animation.key<Interpolator<*>>(time, interpolator, value)
            }
        }

        companion object {
            fun create(): Builder {
                return Builder()
            }
        }
    }
}
