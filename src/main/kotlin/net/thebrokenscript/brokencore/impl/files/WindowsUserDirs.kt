package net.thebrokenscript.brokencore.impl.files

import net.thebrokenscript.brokencore.api.files.PathUtil
import net.thebrokenscript.brokencore.api.files.UserDirs
import net.thebrokenscript.brokencore.api.util.system.Environ
import java.io.File

object WindowsUserDirs : UserDirs {
    override fun home(): File = File(Environ["USERPROFILE"]!!)

    override fun desktop(): File =
        queryShellFolder("Desktop") ?: home().resolve("Desktop")

    private fun queryShellFolder(name: String): File? {
        return try {
            val proc = ProcessBuilder(
                "reg", "query",
                "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Shell Folders",
                "/v", name
            ).redirectErrorStream(true).start()

            val output = proc.inputStream.readAllBytes().toString(Charsets.UTF_8)
            if (proc.waitFor() != 0) return null

            val line = output.lineSequence().firstOrNull { it.trim().startsWith(name) } ?: return null
            val path = line.substringAfter("REG_SZ").trim()
            path.takeIf { it.isNotBlank() && PathUtil.isValid(it) }?.let(::File)
        } catch (_: Exception) {
            null
        }
    }
}
