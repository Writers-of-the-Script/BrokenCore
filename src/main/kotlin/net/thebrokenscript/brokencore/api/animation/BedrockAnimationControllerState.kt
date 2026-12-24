package net.thebrokenscript.brokencore.api.animation

import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi

@ExperimentalAnimationApi
data class BedrockAnimationControllerState(
    val blendTime: Int,
    val animations: HashMap<String, BedrockAnimation>,
    val transitions: HashMap<String, () -> Float>,
    val entry: (() -> Unit)?,
    val exit: (() -> Unit)?
) {
    var animation: String = ""
    var transition: String = ""
}