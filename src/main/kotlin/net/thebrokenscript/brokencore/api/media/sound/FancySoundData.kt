package net.thebrokenscript.brokencore.api.media.sound

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.util.serde.ExtraEndecs

data class FancySoundData(
    val soundEvent: SoundEvent,
    val source: SoundSource,
    val volume: Float,
    val pitch: Float,
    val looping: Boolean,
    val x: Double,
    val y: Double,
    val z: Double,
    val persistAcrossDimensions: Boolean = false,
    val effects: AudioEffectChain
) {
    class Packet : EndecPacket<Packet, FancySoundData>(ENDEC) {
        override val id = BCApi.id("fancy_sound")
        override fun handle(
            data: FancySoundData,
            cx: PacketHandlerContext
        ) {
            if (!cx.isServerbound) {
                val audio = FancyAudio.play(
                    data.soundEvent,
                    data.source,
                    data.x, data.y, data.z,
                    data.volume,
                    data.pitch,
                    data.looping,
                    persistAcrossDimensions = data.persistAcrossDimensions
                )
                data.effects.forEach {
                    audio.addEffect(it)
                }
            }
        }
    }
    companion object {

        val ENDEC: Endec<FancySoundData> = StructEndecBuilder.of(
            ExtraEndecs.SOUND_EVENT.fieldOf("event", FancySoundData::soundEvent),
            Endec.INT.fieldOf("source", {instance -> instance.source.ordinal}),
            Endec.FLOAT.fieldOf("volume", FancySoundData::volume),
            Endec.FLOAT.fieldOf("pitch", FancySoundData::pitch),
            Endec.BOOLEAN.fieldOf("looping", FancySoundData::looping),
            Endec.BOOLEAN.fieldOf("persist", FancySoundData::persistAcrossDimensions),
            Endec.DOUBLE.fieldOf("x", FancySoundData::x),
            Endec.DOUBLE.fieldOf("y", FancySoundData::y),
            Endec.DOUBLE.fieldOf("z", FancySoundData::z),
            AudioEffectChain.ENDEC.fieldOf("effects", FancySoundData::effects)
        ) { event, source, volume, pitch, looping, persist, x, y, z, effects ->
            FancySoundData(
                event, SoundSource.entries[source], volume, pitch, looping, x, y, z, persist, effects
            )
        }
    }
}