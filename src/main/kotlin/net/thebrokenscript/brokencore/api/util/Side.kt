package net.thebrokenscript.brokencore.api.util

/**
 * The side of Minecraft.
 */
// The hell do I even write for these docs???
enum class Side {
    /**
     * Represents the client side of Minecraft.
     */
    CLIENT,

    /**
     * Represents the dedicated server of Minecraft.
     */
    SERVER,

    /**
     * Represents both the client and server sides of Minecraft.
     */
    BOTH;

    fun isCompatible(current: Side) = when (this) {
        BOTH -> true
        CLIENT -> current == CLIENT
        SERVER -> current == SERVER
    }
}