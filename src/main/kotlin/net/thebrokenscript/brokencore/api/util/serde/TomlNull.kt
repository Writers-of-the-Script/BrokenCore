package net.thebrokenscript.brokencore.api.util.serde

import io.github.wasabithumb.jtoml.comment.Comments
import io.github.wasabithumb.jtoml.value.TomlValue

@Suppress("NonExtendableApiUsage", "UnstableApiUsage")
object TomlNull : TomlValue {
    override fun creationTime(): Long = 0
    override fun flags(): Int = 1 // F_CONSTANT
    override fun flags(flags: Int): TomlValue = this
    override fun comments(): Comments = Comments.empty()
}
