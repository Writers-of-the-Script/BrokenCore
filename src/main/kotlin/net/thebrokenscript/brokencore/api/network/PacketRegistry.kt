package net.thebrokenscript.brokencore.api.network

import net.minecraft.resources.ResourceLocation

object PacketRegistry {
    private val prototypes = HashMap<ResourceLocation, BasePacket<*>>()

    fun register(proto: BasePacket<*>) { prototypes[proto.id] = proto }
    operator fun get(id: ResourceLocation): BasePacket<*>? = prototypes[id]
}