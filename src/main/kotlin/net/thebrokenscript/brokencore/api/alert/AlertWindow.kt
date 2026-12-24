package net.thebrokenscript.brokencore.api.alert

import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import java.io.IOException
import java.nio.file.Files
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream
import kotlin.io.path.deleteExisting
import kotlin.io.path.exists
import kotlin.io.path.outputStream

class AlertWindow(private val title: String, private val message: String) {
    fun show() {
        if (!PlatformUtil.isClientSide()) return

        if (!file.exists()) {
            makeJar()
        }

        ProcessBuilder(java, "-jar", file.toAbsolutePath().toString(), title, message)
            .inheritIO()
            .start()
    }

    private fun makeJar() {
        val resourceList = listOf(
            "net/thebrokenscript/brokencore/impl/alert/AlertWindowInner.class",
            "lwjgl.png"
        )

        JarOutputStream(file.outputStream()).use { jar ->
            jar.putNextEntry(JarEntry("META-INF/MANIFEST.MF"))
            jar.write("Main-Class: net.thebrokenscript.brokencore.impl.alert.AlertWindowInner\n".toByteArray())
            jar.closeEntry()

            for (resource in resourceList) {
                jar.putNextEntry(JarEntry(resource))
                javaClass.classLoader.getResourceAsStream(resource).use {
                    if (it == null) {
                        throw IOException("Resource $resource not found in classpath")
                    }

                    it.copyTo(jar)
                }
            }

            jar.flush()
        }

        if (!file.exists()) {
            throw IOException("Failed to create JAR file at ${file.toAbsolutePath()}")
        }
    }

    companion object {
        private val java: String
            get() = ProcessHandle.current().info().command().orElse("java")!!

        private val file = Files.createTempFile("alert-window", ".jar").also {
            it.deleteExisting()
            it.toFile().deleteOnExit()
        }
    }
}
