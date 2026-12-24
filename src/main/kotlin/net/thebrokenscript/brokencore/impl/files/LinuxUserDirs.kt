package net.thebrokenscript.brokencore.impl.files

import net.thebrokenscript.brokencore.api.files.PathUtil
import net.thebrokenscript.brokencore.api.files.UserDirs
import net.thebrokenscript.brokencore.api.util.system.Environ
import java.io.File
import java.io.IOException
import java.lang.ProcessBuilder.Redirect

object LinuxUserDirs : UserDirs {
    fun xdgDir(name: String): File? {
        // as I understand it xdg-user-dirs will return inaccessible folders inside Modrinth's sandbox
        // so we just skip this and go back to $HOME + Desktop since that'll be the right folder
        if (Environ["INSIDE_MODRINTH_SANDBOX"] != null) {
            return null
        }

        val fromTool = try {
            val proc = ProcessBuilder("xdg-user-dir", name)
                .redirectOutput(Redirect.PIPE).redirectError(Redirect.PIPE).start()
            if (proc.waitFor() != 0) null
            else proc.inputStream.readAllBytes().toString(Charsets.UTF_8).trim()
                .takeIf { PathUtil.isValid(it) }
        } catch (_: IOException) {
            null
        }

        return fromTool?.let(::File)
            ?: Environ["XDG_DESKTOP_DIR"]?.let(::File)
            ?: parseUserDirsConfig(name)
    }

    private fun parseUserDirsConfig(name: String): File? {
        val cfg = home().resolve(".config/user-dirs.dirs")
        if (!cfg.exists()) return null
        val regex = Regex("""XDG_${name}_DIR="(.+)"""")
        val match = regex.find(cfg.readText()) ?: return null
        val raw = match.groupValues[1].replace($$"$HOME", home().path)
        return raw.takeIf { PathUtil.isValid(it) }?.let(::File)
    }

    override fun home(): File = File(Environ["HOME"]!!)
    override fun desktop(): File = xdgDir("DESKTOP") ?: home().resolve("Desktop")
}