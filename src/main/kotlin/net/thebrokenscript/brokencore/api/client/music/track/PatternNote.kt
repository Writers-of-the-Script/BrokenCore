package net.thebrokenscript.brokencore.api.client.music.track


class PatternNote(
    var time: Double,
    var length: Double,
    var panning: Double,
    var velocity: Double,
    var note: Note,
    var slide: Boolean = false,
    var portamento: Boolean = false
) {
    var held = false; @JvmSynthetic internal set
    var holdTime = 0.0; @JvmSynthetic internal set
}