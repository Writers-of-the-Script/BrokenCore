package net.thebrokenscript.brokencore.api.animation.value_animation

import net.thebrokenscript.brokencore.api.animation.value_animation.interpolator.Interpolator
import java.util.*
import java.util.function.Consumer
import kotlin.math.max
import kotlin.math.min


@Suppress("unused")
open class VarAnimation<T> {
    //region Variables
    var keyframeCount: Int = 0
        private set
    private var keyframes = LinkedHashMap<Int, Pair<Interpolator<T>, T>>()
    private val loops: Boolean
    private var keyframe = 0
    private var keyframeLength = 0
    private var keyframeTime = 0

    //endregion
    //region Int Getters
    var length: Int = 0
        private set
    var time: Int = 0
        private set
    private var currentKeyframeStartTime = 0
    private var nextKeyframeStartTime = 0

    //endregion
    //region Float Getters
    private var animationProgress: Float = 0f
    private var playing = false
    private var currentInterpolator: Interpolator<T>? = null
    private var currentValue: T? = null
    private var nextValue: T? = null
    private var secondNextValue: T? = null
    private var lastValue: T? = null
    private var baked = false
    private lateinit var bakedFrames: Array<T>
    private var genericInterpolator: Interpolator<T>? = null

    //endregion
    //region Methods
    //region Constructor Methods
    constructor(loops: Boolean) {
        this.loops = loops
    }

    protected constructor(loops: Boolean, length: Int) {
        this.loops = loops
        this.length = length
    }

    //endregion
    //region Builder Methods
    @Suppress("UNCHECKED_CAST")
    fun <I : Interpolator<*>> key(time: Int, interpolator: I, value: T): VarAnimation<T> {
        if (baked) throw RuntimeException("Attempted to add a keyframe to baked animation")
        if (genericInterpolator == null) genericInterpolator = interpolator as Interpolator<T>
        keyframeCount += 1
        keyframes[time] = Pair(interpolator, value) as Pair<Interpolator<T>, T>
        length = max(time, length)
        onKeyframeAdded(interpolator as Interpolator<T>, value, time)
        return this
    }

    /***
     * Bakes the animation for better performance, but clears all keyframe data and makes the animation read only.
     * @return itself
     */
    @Suppress("UNCHECKED_CAST")
    fun bake(): VarAnimation<T> {
        if (baked) return this
        bakedFrames = arrayOfNulls<Any>(length + 1) as Array<T>
        for (i in 0..<length + 1) {
            bakedFrames[i] = getValueAtTime(i)!!
        }
        baked = true
        stop(false)
        keyframes.clear()
        return this
    }
    //endregion
    //region Tick Methods
    /**
     * Invoke once per game tick or things will break
     */
    fun tick() {
        if (playing) {
            onTickStart(false, currentInterpolator, currentValue, time)
            if (baked) bakedTick() else unbakedTick()
            onTickEnd(false, currentInterpolator, currentValue, time)
        }
    }

    private fun bakedTick() {
        onTickStart(true, null, currentValue, time)
        lastValue = if (currentValue != null) currentValue else bakedFrames[0]
        currentValue = bakedFrames[time]
        if (loops) time = (time + 1) % (length + 1)
        else if (time < length) time += 1
        if (time == length) {
            onAnimationEnd(true, null, currentValue, length)
            if (!loops) stop()
        }
        onTickEnd(true, null, currentValue, time)
    }

    private fun unbakedTick() {
        if (keyframeCount < 2) return
        animationProgress = time.toFloat() / length
        val first = keyframes.keys.stream().toList()[keyframe]
        var second = first // starts as "first" in case the next keyframe is nonexistent
        if (hasNext()) {
            second = keyframes.keys.stream().toList()[keyframe + 1]
        }
        keyframeLength = second - first
        if (time >= nextKeyframeStartTime) {
            keyframe += 1
            currentKeyframeStartTime = nextKeyframeStartTime
            if (hasNext()) nextKeyframeStartTime = keyframes.keys.stream().toList()[keyframe + 1]
            keyframeTime = 0
        }
        if (time >= length) {
            if (loops) {
                currentKeyframeStartTime = keyframes.keys.stream().toList().first()
                if (hasNext()) {
                    nextKeyframeStartTime = keyframes.keys.stream().toList()[1]
                    nextValue = keyframes.values.stream().toList()[1].right
                }
                currentValue = keyframes.values.stream().toList().first().right
                keyframe = 0
                keyframeTime = 0
                time = 0
            }
            onAnimationEnd(false, null, currentValue, length)
        } else {
            time = if (loops) (time + 1) % (length) else time + 1
            keyframeTime += 1
        }
        nextValue = keyframes.values.stream().toList()[min(keyframe + 1, keyframes.size - 1)].right
        lastValue = keyframes.values.stream().toList()[max(keyframe - 1, 0)].right
        secondNextValue = keyframes.values.stream().toList()[min(keyframe + 2, keyframes.size - 1)].right
        currentInterpolator = keyframes[currentKeyframeStartTime]!!.left
        currentKeyframeStartTime = first
        currentValue = keyframes.values.stream().toList()[keyframe].right
    }

    //endregion
    //region Blend Methods
    /**
     * Blends animations with the provided easing type
     * @param max Upper blend value
     * @param weight Blend bias
     * @param blendEasing Easing type to blend with
     * @return Blended value
     */
    fun blend(max: VarAnimation<T>, weight: Float, blendEasing: Easing, minTime: Int, maxTime: Int): T? {
        if (keyframeCount < 2 || max.keyframeCount < 2) return null
        return genericInterpolator!!.withEasing(
            blendEasing, weight, getValueAtTime(minTime)!!, max.getValueAtTime(maxTime)!!
        )
    }

    /**
     * Blends animations linearly
     * @param max Upper blend value
     * @param weight Blend bias
     * @return Blended value
     */
    @JvmOverloads
    fun blend(max: VarAnimation<T>, weight: Float, blendEasing: Easing = Easing.LINEAR): T? {
        if (keyframeCount < 2 || max.keyframeCount < 2) return null
        return genericInterpolator!!.withEasing(blendEasing, weight, get()!!, max.get()!!)
    }

    //endregion
    //region Playback Methods
    @JvmOverloads
    fun stop(notify: Boolean = true) {
        if (keyframeCount < 2) return
        else if (notify) onStopped(baked, currentInterpolator, currentValue, time)
        onPlaybackFunction(true)
        time = 0
        playing = false
        if (!baked) {
            currentInterpolator = genericInterpolator
            keyframeTime = 0
            keyframe = 0
            keyframeLength = getIndexedKeyTime(1)
            currentValue = getIndexedKeyValue(0)!!.right
            currentKeyframeStartTime = getIndexedKeyTime(0)
            nextKeyframeStartTime = getIndexedKeyTime(1)
        }
    }

    fun pause() {
        playing = false
        if (keyframeCount > 1) onPaused(baked, currentInterpolator, currentValue, time)
    }

    @JvmOverloads
    fun play(fromStart: Boolean = false, notifyStopped: Boolean = true) {
        if (keyframeCount < 2) return
        else if (fromStart) stop(notifyStopped)
        else onPlaybackFunction(false)
        playing = true

        onPlayed(baked, currentInterpolator, currentValue, time)
    }

    private fun onPlaybackFunction(fromStart: Boolean) {
        if (keyframeCount < 2) return
        if (fromStart) {
            currentValue = keyframes.values.stream().toList().first().right
            nextValue = keyframes.values.stream().toList()[1].right
            val first: Int = keyframes.keys.stream().toList().first()
            val second = keyframes.keys.stream().toList()[1]
            keyframeLength = second - first
            nextKeyframeStartTime = second
            currentKeyframeStartTime = first
            keyframeTime = 0
            time = 0
            keyframe = 0
            lastValue = null
            secondNextValue = if (1 < keyframes.size) { // when I was finishing this I was exhausted
                keyframes.values.stream().toList()[1].right
            } else {
                keyframes.values.stream().toList().last().right
            }
        } else {
            val first: Int = keyframes.keys.stream().toList().first()
            var second = first
            currentValue = keyframes.values.stream().toList()[keyframe].right
            if (hasNext()) {
                second = keyframes.keys.stream().toList()[keyframe + 1]
                nextValue = keyframes.values.stream().toList()[keyframe + 1].right
            }
            if (keyframe - 1 > -1) {
                lastValue = keyframes.values.stream().toList()[keyframe - 1].right
            }
            nextKeyframeStartTime = second

            keyframeLength = second - first
        }
    }

    //endregion
    //region Other Methods

    fun copy(): VarAnimation<T> {
        val copied = VarAnimation<T>(loops, length)
        for ((key, value) in keyframes) {
            copied.key(key, value.left, value.right)
        }
        return copied
    }

    fun forEachValue(consumer: Consumer<T>) {
        keyframes.values.forEach { pair ->
            consumer.accept(pair.right)
        }
    }

    override fun toString(): String {
        val builder = StringBuilder()
        keyframes.forEach { (k, v) ->
            builder.append("time: $k, easing: ${v.left.easing::class.simpleName}, value: ${v.right}\n")
        }
        return builder.toString()
    }

    //endregion
    //region Extension Methods
    /**
     * @param interpolator current interpolator, null if the animation is baked
     * @param value the animations current interpolated value
     * @param time current tick the animation is on
     */
    fun onKeyframeAdded(interpolator: Interpolator<T>?, value: T?, time: Int) {}

    /**
     * @param interpolator current interpolator, null if the animation is baked
     * @param value the animations current interpolated value
     * @param time current tick the animation is on
     */
    fun onStopped(baked: Boolean, interpolator: Interpolator<T>?, value: T?, time: Int) {}

    /**
     * @param interpolator current interpolator, null if the animation is baked
     * @param value the animations current interpolated value
     * @param time current tick the animation is on
     */
    fun onPaused(baked: Boolean, interpolator: Interpolator<T>?, value: T?, time: Int) {}

    /**
     * @param interpolator current interpolator, null if the animation is baked
     * @param value the animations current interpolated value
     * @param time current tick the animation is on
     */
    fun onPlayed(baked: Boolean, interpolator: Interpolator<T>?, value: T?, time: Int) {}

    /**
     * @param interpolator current interpolator, null if the animation is baked
     * @param value the animations current interpolated value
     * @param time current tick the animation is on
     */
    fun onAnimationEnd(baked: Boolean, interpolator: Interpolator<T>?, value: T?, time: Int) {}

    /**
     * @param interpolator current interpolator, null if the animation is baked
     * @param value the animations current interpolated value
     * @param time current tick the animation is on
     */
    fun onTickStart(baked: Boolean, interpolator: Interpolator<T>?, value: T?, time: Int) {}

    /**
     * @param interpolator current interpolator, null if the animation is baked
     * @param value the animations current interpolated value
     * @param time current tick the animation is on
     */
    fun onTickEnd(baked: Boolean, interpolator: Interpolator<T>?, value: T?, time: Int) {}

    //endregion
    //endregion
    //region Getters
    //region Value Getters
    fun getKeyPair(index: Int): Pair<Int, Int>? {
        if (baked) return null
        if (keyframeCount < 2) return null
        return if (nextKeyframeExists(index)) {
            Pair(
                keyframes.keys.toTypedArray()[index], keyframes.keys.toTypedArray()[index + 1]
            )
        } else {
            if (index >= keyframeCount - 1) Pair(
                keyframes.keys.toTypedArray()[keyframeCount - 2], keyframes.keys.toTypedArray()[keyframeCount - 1]
            ) else Pair(
                keyframes.keys.toTypedArray()[0], keyframes.keys.toTypedArray()[1]
            )
        }
    }

    fun getClosestKeyPair(time: Int): Pair<Int, Int>? {
        if (!baked) {
            val keyTimes: Array<Int> = keyframes.keys.toTypedArray()
            Arrays.sort(keyTimes)
            for (i in 0..<keyframeCount - 1) {
                val minKeyTime: Int = keyTimes[i]
                val maxKeyTime: Int = keyTimes[i + 1]
                if (minKeyTime - time >= 0) {
                    return Pair(keyTimes[i], keyTimes[i + 1])
                }
                if (maxKeyTime - time >= 0) {
                    return Pair(keyTimes[i], keyTimes[i + 1])
                }
            }
        }
        return null
    }

    fun getValueAtTime(time: Int): T? {
        return getValueAtTime(time, 0f)
    }

    fun getValueAtTime(time: Int, tickDelta: Float, fallback: T): T {
        return getValueAtTime(time, 0f) ?: fallback
    }

    @Suppress("UNCHECKED_CAST")
    val type: Class<T>
        get() {
            if (keyframes.isNotEmpty()) {
                val value = ArrayList(
                    keyframes.values
                ).first().right
                return value!!.javaClass as Class<T>
            } else {
                throw RuntimeException("Cant get type with no keyframes")
            }
        }

    /**
     * Use before invoking [VarAnimation.tick] for value accuracy.
     * Uses the client's tick delta
     * @return Current value
     */
    @JvmOverloads
    fun get(frameDelta: Float = 0f): T? {
        if (keyframeCount < 2) {
            return null
        } else {
            if (currentValue == null || nextValue == null || currentInterpolator == null) {
                return if (baked) bakedFrames[0] else getIndexedKeyValue(0)!!.right
            }
            return currentInterpolator!!.interpolate(
                getCurrentKeyframeProgress(frameDelta),
                currentValue!!,
                nextValue!!,
                if (lastValue != null) lastValue!! else currentValue!!,
                secondNextValue!!
            )
        }
    }

    fun getValueAtTime(time: Int, tickDelta: Float): T? {
        if (baked) return bakedFrames[time]
        else {
            val pair = getClosestKeyPair(time)
            if (pair != null) {
                val min = pair.left
                val max = pair.right
                val left = keyframes[min]!!
                val right = keyframes[max]!!
                val minVal = left.right
                val maxVal = right.right
                val interpolator = left.left
                val delta = ((time + tickDelta) - min) / (max - min)
                return interpolator.interpolate(delta, minVal, maxVal)
            } else {
                return null
            }
        }
    }

    fun currentKeyValue(): T? {
        return keyframes.values.stream().toList()[keyframe]?.right
    }

    fun getIndexedKeyValue(index: Int): Pair<Interpolator<T>, T>? {
        return if (baked) null
        else keyframes.values.toTypedArray()[index]
    }

    //endregion
    //region Boolean Getters
    fun nextKeyframeExists(index: Int): Boolean {
        return index >= 0 && index < keyframeCount - 1
    }

    fun hasNext(): Boolean {
        return keyframe + 1 < keyframes.size
    }

    fun hasKeyAtTime(time: Int): Boolean {
        return getIndexForTime(time) != -1
    }

    fun isPlaying(): Boolean {
        return playing && keyframeCount > 1
    }

    fun loops(): Boolean {
        return loops
    }

    val isEmpty: Boolean
        get() = keyframeCount == 0

    fun getCurrentKeyframeProgress(frameDelta: Float): Float {
        return if (baked) 0f else lerp(
            frameDelta, keyframeTime.toFloat(), (keyframeTime + 1).toFloat()
        ) / (if (keyframeLength > 0) keyframeLength else 1)
    }

    val currentKeyframeProgress: Float
        get() = getCurrentKeyframeProgress(0f)

    fun getDeltaForTime(time: Int): Float {
        if (!baked) {
            val pair = getClosestKeyPair(time)
            if (pair != null) {
                val min = pair.left
                val max = pair.right
                return (time - min).toFloat() / max
            }
        }
        return 0f
    }

    fun getIndexedKeyTime(index: Int): Int {
        return if (baked) 0
        else keyframes.keys.toTypedArray()[index]
    }

    fun getIndexForTime(time: Int): Int {
        var i = 0
        for (t in keyframes.keys) {
            if (t == time) return i
            i += 1
        }
        return -1
    }

    fun getCurrentKeyframeStartTime(): Int {
        return if (baked) 0 else currentKeyframeStartTime
    }

    fun getKeyframe(): Int {
        return if (baked) 0 else keyframe
    }

    fun getKeyframeLength(): Int {
        return if (baked) 0 else keyframeLength
    }

    fun getKeyframeTime(): Int {
        return if (baked) 0 else keyframeTime
    }


    fun getNextKeyframeStartTime(): Int {
        return if (baked) 0 else nextKeyframeStartTime
    }

    val keyTimes: List<Int>
        //endregion
        get() = keyframes.keys.toList()

    val values: List<T>
        get() {
            val lst = keyframes.values.toList()
            return lst.map { it.right }
        }


    //endregion
    //endregion
    @JvmRecord
    data class Pair<A, B>(val left: A, val right: B)

    companion object {
        private fun lerp(delta: Float, start: Float, end: Float): Float {
            return start + delta * (end - start)
        }
    }
}