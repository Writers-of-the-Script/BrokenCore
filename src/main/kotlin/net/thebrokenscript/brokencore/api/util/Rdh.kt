package net.thebrokenscript.brokencore.api.util

// rdh.
object Rdh {
    private val RDH_REGEX = Regex("\\b\\S+\\b")

    fun rdhify(s: String) = s.replace("null", "rdh").replace(RDH_REGEX) {
        if (it.value.contains("rdh")) it.value else "rdh"
    }
}