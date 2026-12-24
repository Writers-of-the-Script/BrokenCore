package net.thebrokenscript.brokencore.api.client.music.track

interface MusicPattern {
    fun noteAt(time: Double): PatternNote?
}