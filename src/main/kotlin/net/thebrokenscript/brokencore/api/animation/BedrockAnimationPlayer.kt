package net.thebrokenscript.brokencore.api.animation

import net.minecraft.world.entity.LivingEntity
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi

@Suppress("unused")
@ExperimentalAnimationApi
class BedrockAnimationPlayer(private var library: BedrockAnimationLibrary) {
    private var tick = 0
    private var animation: BedrockAnimation? = null
    private var controller: BedrockAnimationController? = null
    private var playing = false
    private var animationName: String? = null
    private var lastAnimationName: String? = null
    private var entity: LivingEntity? = null
    private var otherContext: HashMap<String, (BedrockAnimationPlayer) -> Double> = HashMap()

    operator fun unaryPlus() {
        tick()
    }

    fun isPlaying() = playing

    fun unbindQuery(name: String): ((BedrockAnimationPlayer) -> Double)? {
        return otherContext.remove(name)
    }

    fun bindQuery(name: String, func: (BedrockAnimationPlayer) -> Double) {
        otherContext[name] = func
    }




    fun setAnimation(animation: String?) {
        lastAnimationName = animationName
        this.animationName = animation
        this.animation = getAnimation(animation)
    }


    private fun getAnimation(name: String?): BedrockAnimation {
        val anim: BedrockAnimation =
            library.getAnim(name)
                ?: throw RuntimeException("Attempted to get nonexistent animation '$animationName'")
        return anim
    }

    fun play(fromBeginning: Boolean = false) {
        if (fromBeginning) tick = 0
        playing = true
        animation!!.play(fromBeginning)
    }

    fun pause() {
        playing = false
        animation!!.pause()
    }

    fun stop() {
        playing = false
        tick = 0
        animation!!.stop()
    }

    fun getTime(tickDelta: Float): Float {
        return ((tick + tickDelta) / 20f)
    }

    fun tick() {
        if (library.isOutdated) {
            library = BedrockLoader.getAnimationLibrary(library.name!!)!!
            setAnimation(animationName)
            play(true)
        }
        if (controller is BedrockAnimationController) {
            if (controller!!.currentAnimationName != animationName) {
                lastAnimationName = animationName
                animationName = controller!!.currentAnimationName
                animation = getAnimation(animationName)
            }
            controller!!.tick()
        }
        if (animation is BedrockAnimation) {

            if (tick >= animation!!.length) {
                when (animation!!.loopType) {
                    0 -> {
                        tick = 0
                        playing = false
                    }
                    1 -> tick = 0
                    else -> playing = false
                }
            }
            if (playing) {
                animation!!.tick()
                tick += 1
            }
        }
    }

    val tickLength: Int get() {
        if (animation == null) return 1 // 1 to prevent division by 0
        return animation!!.length * 20
    }

    val animLength: Float get() = (if (animation == null) 0 else animation!!.length).toFloat()

    // keep the null checks as when applying from the render thread after an animation change it can be null due to concurrency
    fun applyTo(model: BedrockModel, tickDelta: Float, blendWith: BedrockAnimationPlayer, blendWeight: Float) {
        if (animation != null) {
            animation!!.apply(model, tickDelta, blendWith.animation, blendWeight)
        }
    }

    fun applyTo(model: BedrockModel, tickDelta: Float) {
        if (animation != null) {
            var blendWeight = 0f
            var lastAnim: BedrockAnimation? = null
            if (controller is BedrockAnimationController) {
                blendWeight = controller!!.getTransitionDelta(tickDelta)
                lastAnim = library.getAnim(lastAnimationName)
            }
            animation!!.apply(model, tickDelta, lastAnim, blendWeight)
        }
    }
}
