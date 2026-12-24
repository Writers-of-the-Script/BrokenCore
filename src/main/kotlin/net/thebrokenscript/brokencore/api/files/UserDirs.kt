package net.thebrokenscript.brokencore.api.files

import net.thebrokenscript.brokencore.impl.files.PlatformUserDirs
import java.io.File

interface UserDirs {
    fun home(): File
    fun desktop(): File

    companion object : UserDirs by PlatformUserDirs.detect()
}
