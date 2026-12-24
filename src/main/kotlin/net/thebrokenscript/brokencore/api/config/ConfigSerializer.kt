package net.thebrokenscript.brokencore.api.config

import com.electronwill.nightconfig.core.UnmodifiableConfig
import io.netty.buffer.Unpooled
import net.minecraft.core.RegistryAccess
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.neoforged.neoforge.common.ModConfigSpec

object ConfigSerializer {
    fun serialize(id: String, conf: Config.Base): FriendlyByteBuf {
        val buf = FriendlyByteBuf(Unpooled.buffer())
        val map = mutableMapOf<String, Any>()
        val cfg = conf.specification

        buf.writeUtf(id)
        buf.writeEnum(conf.type)

        forEachValue(cfg.values.valueMap()) { k, v ->
            map[k] = v.get()
            buf.writeUtf(k)
            autoWrite(buf, v.get())
        }

        return buf
    }

    fun serialize(id: String, conf: Config.Base, regs: RegistryAccess): RegistryFriendlyByteBuf {
        val buf = RegistryFriendlyByteBuf(Unpooled.buffer(), regs)
        val map = mutableMapOf<String, Any>()
        val cfg = conf.specification

        buf.writeUtf(id)
        buf.writeEnum(conf.type)

        forEachValue(cfg.values.valueMap()) { k, v ->
            map[k] = v.get()
            buf.writeUtf(k)
            autoWrite(buf, v.get())
        }

        return buf
    }

    private fun typeTag(data: Any) = when (data) {
        is Boolean -> 0
        is Int -> 1
        is Float -> 2
        is String -> 3
        is Double -> 4
        is Long -> 5
        is Short -> 6
        is Byte -> 7
        is Enum<*> -> 8
        is Char -> 9
        is List<*> -> 10
        is Map<*, *> -> 11
        is ByteArray -> 12

        else -> error("Unknown config value type: $data")
    }

    @Suppress("UNCHECKED_CAST")
    private fun autoRead(buf: FriendlyByteBuf): Any = when (val tag = buf.readByte().toInt()) {
        0 -> buf.readBoolean()
        1 -> buf.readInt()
        2 -> buf.readFloat()
        3 -> buf.readUtf()
        4 -> buf.readDouble()
        5 -> buf.readLong()
        6 -> buf.readShort().toInt()
        7 -> buf.readByte().toInt()
        8 -> buf.readEnum(Class.forName(buf.readUtf()) as Class<out Enum<*>>)
        9 -> buf.readChar()
        10 -> buf.readCollection(::ArrayList, ::autoRead)
        11 -> buf.readMap(::HashMap, ::autoRead, ::autoRead)
        12 -> buf.readByteArray()

        else -> error("Unknown config value type tag: $tag")
    }

    private fun autoWrite(buf: FriendlyByteBuf, data: Any) {
        buf.writeByte(typeTag(data))

        when (data) {
            is Boolean -> buf.writeBoolean(data)
            is Int -> buf.writeInt(data)
            is Float -> buf.writeFloat(data)
            is String -> buf.writeUtf(data)
            is Double -> buf.writeDouble(data)
            is Long -> buf.writeLong(data)
            is Short -> buf.writeShort(data.toInt())
            is Byte -> buf.writeByte(data.toInt())

            is Enum<*> -> {
                buf.writeUtf(data.javaClass.name)
                buf.writeEnum(data)
            }

            is Char -> buf.writeChar(data.code)
            is List<*> -> buf.writeCollection(data, ::autoWrite)
            is Map<*, *> -> buf.writeMap(data, ::autoWrite, ::autoWrite)
            is ByteArray -> buf.writeBytes(data)

            else -> error("Unknown config value type: $data")
        }
    }

    fun deserialize(cfg: ModConfigSpec, buf: FriendlyByteBuf) {
        val map = mutableMapOf<String, Any>()

        while (buf.isReadable) {
            map[buf.readUtf()] = autoRead(buf)
        }

        deserialize(cfg, map)
    }

    private fun deserialize(cfg: ModConfigSpec, map: Map<String, Any>) =
        map.forEach { (k, v) -> cfg.values.get<ModConfigSpec.ConfigValue<Any>>(k)?.set(v) }

    private fun forEachValue(map: Map<String, Any>, cb: (String, ModConfigSpec.ConfigValue<*>) -> Unit) =
        forEachValueInner(map, cb)

    private fun forEachValueInner(
        map: Map<String, Any>, cb: (String, ModConfigSpec.ConfigValue<*>) -> Unit, vararg path: String
    ) {
        for ((k, v) in map) {
            when (v) {
                is UnmodifiableConfig -> forEachValueInner(v.valueMap(), cb, *path, k)
                is ModConfigSpec.ConfigValue<*> -> cb(path.joinToString(".") + (if (path.isNotEmpty()) ".$k" else k), v)
                else -> error("Unknown config value type: $v")
            }
        }
    }
}