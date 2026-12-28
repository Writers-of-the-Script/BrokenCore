package net.thebrokenscript.brokencore.api.client.music.track

import net.thebrokenscript.brokencore.api.util.data.DoubleRangeMap

class MusicTrack(
    var time: Double

) {
    @JvmSynthetic internal val patterns = DoubleRangeMap<NotePattern?>()
    fun patternAt(time: Double) = patterns[time]
    fun addPattern(pattern: NotePattern) {
        patterns[pattern.time] = pattern
        patterns[pattern.time + pattern.length] = null
    }
    fun removePattern(pattern: NotePattern) {
        patterns.remove(pattern.time)
    }
}