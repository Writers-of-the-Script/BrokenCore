package net.thebrokenscript.brokencore.impl.files

import net.minecraft.Util
import net.minecraft.Util.OS

object PlatformUserDirs {
    fun detect() = when (Util.getPlatform()) {
        OS.LINUX, OS.SOLARIS -> LinuxUserDirs
        OS.OSX -> MacUserDirs
        OS.WINDOWS -> WindowsUserDirs
        OS.UNKNOWN -> throw IllegalArgumentException("Unsupported OS: ${Util.getPlatform()}")
    }
}
