package net.thebrokenscript.brokencore.api.animation

import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi

@ExperimentalAnimationApi
class BedrockAnimationController(
    var currentStateName: String?,
    val states: MutableMap<String, BedrockAnimationControllerState>,
) {

    var currentAnimationName: String? = "none"
    var currentTransitionName: String?
    var transitionTime: Int = 0


    init {
        currentTransitionName = currentStateName
    }

    fun tick() {
        if (transitionTime > 0) {
            transitionTime--
        }
        val state = states.getOrDefault(currentStateName, null)
        if (state != null) {
            currentAnimationName = state.animation
            currentTransitionName = state.transition
            transitionTime = state.blendTime
        }
    }

    val isTransitioning: Boolean
        get() = transitionTime > 0

    fun getTransitionDelta(tickDelta: Float): Float {
        return if (this.isTransitioning) (transitionTime + tickDelta) / 20f else 0f
    }
    
    fun forEachState(consumer: (String, BedrockAnimationControllerState) -> Unit) {
        states.forEach { 
            consumer.invoke(it.key, it.value)
        }
    }


}
