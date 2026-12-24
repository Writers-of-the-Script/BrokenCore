package net.thebrokenscript.brokencore.api.util.system

import net.minecraft.resources.ResourceLocation
import java.util.concurrent.ConcurrentHashMap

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
}