package net.thebrokenscript.brokencore.api.files

import java.nio.file.Paths

object PathUtil {
    fun isValid(path: String?): Boolean {
        return path != null && try {
            Paths.get(path)
            true
        } catch (_: Exception) {
            false
        }
    }
}