package net.thebrokenscript.brokencore.api.client.music.track

import net.thebrokenscript.brokencore.api.client.music.instrument.AbstractInstrument
import net.thebrokenscript.brokencore.api.util.data.DoubleRangeMap

class NotePattern(
    var time: Double,
    var length: Double,
    var instrument: AbstractInstrument
) : MusicPattern {
    private val notes = DoubleRangeMap<PatternNote?>()
    override fun noteAt(time: Double) = notes[time]
    fun addNote(note: PatternNote) {
        notes[note.time] = note
        notes[note.time + note.length] = null
    }
    fun removeNote(note: PatternNote) = notes.remove(note.time)
    fun relativeTime(time: Double) = time - this.time

}