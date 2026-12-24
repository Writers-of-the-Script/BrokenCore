package net.thebrokenscript.brokencore.api.network

/**
 * The direction a packet travels.
 */
enum class PacketDirection {
    /**
     * A clientbound packet.
     */
    CLIENTBOUND,

    /**
     * A serverbound packet.
     */
    SERVERBOUND
}