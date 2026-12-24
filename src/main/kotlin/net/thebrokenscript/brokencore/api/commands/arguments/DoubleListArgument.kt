package net.thebrokenscript.brokencore.api.commands.arguments

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.synchronization.ArgumentTypeInfo
import net.minecraft.network.FriendlyByteBuf
import net.thebrokenscript.brokencore.api.commands.ArgumentTypeRegistration
import java.util.*

class DoubleListArgument(private val list: List<Double>) : ArgumentType<List<Double>> {
    override fun parse(reader: StringReader): List<Double> {
        reader.expect('(')
        val str = try {
            reader.readStringUntil(')')
        } catch (_: Exception) {
            throw SimpleCommandExceptionType { "Missing Ending ')' for double list" }.create()
        }
        val split = str.replace(Regex("[^0-9.-]"), "").split(",")
        var lastDoubleStr: Pair<Int, String>? = null
        return try {
            buildList {
                var i = 1
                split.forEach {
                    lastDoubleStr = Pair(i, it)
                    add(it.toDouble())
                    i++
                }
            }
        } catch (_: Exception) {
            throw SimpleCommandExceptionType { "Couldn't parse double at arg: ${lastDoubleStr!!.first}, string: ${lastDoubleStr.second}" }.create()
        }
    }


    class Info : ArgumentTypeInfo<DoubleListArgument, Info.Template> {
        override fun serializeToNetwork(template: Template, buffer: FriendlyByteBuf) {
            buffer.writeBitSet(BitSet.valueOf(buildList {
                template.list.forEach {
                    add(it.toRawBits())
                }
            }.toLongArray()))
        }

        @Suppress("WRONG_NULLABILITY_FOR_JAVA_OVERRIDE", "UNCHECKED_CAST", "WRONG_TYPE_FOR_JAVA_OVERRIDE")
        override fun deserializeFromNetwork(buffer: FriendlyByteBuf): Template? {
            try {
                val bitSet = buffer.readBitSet().toLongArray()

                return Template(buildList {
                    bitSet.forEach {
                        add(Double.fromBits(it))
                    }
                })
            } catch (_: ClassNotFoundException) {
                return null
            }
        }

        override fun serializeToJson(template: Template, json: JsonObject) {
            json.add("values", run {
                val arr = JsonArray()
                template.list.forEach {
                    arr.add(it)
                }
                arr
            })
        }

        override fun unpack(argument: DoubleListArgument) = Template(argument.list)

        inner class Template internal constructor(val list: List<Double>) :
            ArgumentTypeInfo.Template<DoubleListArgument> {
            @Suppress("WRONG_NULLABILITY_FOR_JAVA_OVERRIDE")
            override fun instantiate(cx: CommandBuildContext) = DoubleListArgument(list)
            override fun type() = this@Info
        }
    }

    private class Registrar {
        fun register() = ArgumentTypeRegistration.registerByClass(
            DoubleListArgument::class.java, Info()
        )
    }

    companion object {
        fun read(str: String): List<Double> {
            val split = str.replace(Regex("\\(\\)\\s"), "").split(",")
            return buildList {
                split.forEach {
                    add(it.toDouble())
                }
            }
        }

        fun register() = Registrar().register()
    }
}