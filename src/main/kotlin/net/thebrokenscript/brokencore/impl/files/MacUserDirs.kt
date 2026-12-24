package net.thebrokenscript.brokencore.impl.files

import net.thebrokenscript.brokencore.api.files.UserDirs
import net.thebrokenscript.brokencore.api.util.system.Environ
import java.io.File

object MacUserDirs : UserDirs {
    override fun home(): File = File(Environ["HOME"]!!)
    override fun desktop(): File = home().resolve("Desktop")
}
