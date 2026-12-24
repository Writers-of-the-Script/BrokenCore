package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundSource
import net.thebrokenscript.brokencore.api.dsl.chat
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue
import net.thebrokenscript.brokencore.api.dsl.sendSound
import net.thebrokenscript.brokencore.api.dsl.tryBroadcastSound
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCChatResponseActions {
    @JvmSynthetic internal val locations = mutableListOf<ResourceLocation>()

    init {
        BCReg.chatResponseAction("say", "Params: ('delay' Int), ('sequence' Array[String])") {
            val delay = it["delay"].asLong
            val sequence = it["sequence"].asJsonArray
            var i = 1
            sequence.forEach { msg ->
                val msg = msg.asString.let { msg ->
                    if (msg.startsWith("translatable:")) Component.translatable(msg.replaceFirst("translatable:", ""))
                    else Component.literal(msg)
                }
                server.queue.add(delay * i) {
                    level().chat(msg)
                }
                i++
            }
        }
        BCReg.chatResponseAction("user_chat", "Params: ('delay' Int), ('user' String), ('sequence' Array[String])") {
            val delay = it["delay"].asLong
            val user = it["user"].asString.let { msg ->
                if (msg.startsWith("translatable:")) Component.translatable(msg.replaceFirst("translatable:", ""))
                else Component.literal(msg)
            }
            val sequence = it["sequence"].asJsonArray
            var i = 1

            sequence.forEach { msg ->
                val msg = msg.asString.let { msg ->
                    if (msg.startsWith("translatable:")) Component.translatable(msg.replaceFirst("translatable:", ""))
                    else Component.literal(msg)
                }
                server.queue.add(delay * i) {
                    level().chat(Component.translatable("chat.type.text", user, msg))
                }
                i++
            }
        }
        BCReg.chatResponseAction("play_sound", "Params: ('sound' ResourceLocation) ('sender_only', Boolean(false)) ('volume' Float(1f)), ('pitch' Float(1f)), ('ranged' Boolean(false)), ('source' String(neutral), ('delay', Int(0))") { json ->
            val sound = BuiltInRegistries.SOUND_EVENT[ResourceLocation.tryParse(json["sound"].asString)] ?: return@chatResponseAction
            val volume = if (json.has("volume")) json["volume"].asFloat else 1f
            val pitch = if (json.has("pitch")) json["pitch"].asFloat else 1f
            val delay = if (json.has("delay")) json["delay"].asLong else 0
            val local = if (json.has("ranged")) json["ranged"].asInt == 1 else false
            val senderOnly = if (json.has("sender_only")) json["sender_only"].asInt == 1 else false
            val sourceName = if (json.has("source")) json["source"].asString else "neutral"
            val source = SoundSource.entries.find {
                it.name == sourceName
            } ?: SoundSource.NEUTRAL
            server.queue.add(delay) {
                if (senderOnly) sendSound(sound, volume, pitch, source)
                else if (local) level().tryBroadcastSound(sound, volume, pitch, source) else serverLevel().players().forEach {
                    it.sendSound(sound, volume, pitch, source)
                }
            }
        }
    }
}