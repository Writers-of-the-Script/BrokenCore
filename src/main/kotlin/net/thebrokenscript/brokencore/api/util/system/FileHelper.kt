package net.thebrokenscript.brokencore.api.util.system

import net.minecraft.resources.ResourceLocation
import java.io.File
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import kotlin.io.path.exists

object FileHelper {
    private val cache = ConcurrentHashMap<String, Boolean>()

    @JvmStatic
    fun fileExists(path: String): Boolean {
        return cache.computeIfAbsent(path) { FileHelper::class.java.classLoader.getResource(path) != null }
    }

    @JvmStatic
    fun fileExists(loc: ResourceLocation): Boolean {
        return fileExists(getResourceAsPath(loc))
    }

    @JvmStatic
    fun getResourceAsPath(loc: ResourceLocation): String {
        return "/assets/" + loc.namespace + "/" + loc.path
    }
    @JvmStatic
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

    @JvmStatic
    fun readFileOrNull(absolutePath: Path) = absolutePath.toFile().run {
        if (exists()) readBytes()
        else null
    }

    @JvmStatic
    fun readFileContentsOrNull(absolutePath: Path) = absolutePath.toFile().run {
        if (exists()) readText()
        else null
    }

    @JvmStatic
    fun fileExists(absolutePath: Path) = absolutePath.exists()

}