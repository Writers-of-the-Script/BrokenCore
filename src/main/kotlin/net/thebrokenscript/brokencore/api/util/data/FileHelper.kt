package net.thebrokenscript.brokencore.api.util.data

import java.io.File
import java.nio.file.Path
import kotlin.io.path.exists

object FileHelper {
    fun iterateDirectoryTree(
        absolutePath: Path,
        consumer: (relative: Path, isDirectory: Boolean) -> Unit
    ) {
        val rootDir = absolutePath.toFile()
        fun recurse(dir: File) {
            dir.listFiles()?.forEach {
                val isDir = it.isDirectory
                if (isDir) recurse(it)
                consumer(dir.toPath(), isDir)
            }
        }
        if (rootDir.exists() && rootDir.isDirectory) {
            recurse(rootDir)
        }
    }

    fun readFileOrNull(absolutePath: Path) = absolutePath.toFile().run {
        if (exists()) readBytes()
        else null
    }

    fun readFileContentsOrNull(absolutePath: Path) = absolutePath.toFile().run {
        if (exists()) readText()
        else null
    }

    fun fileExists(absolutePath: Path) = absolutePath.exists()
}