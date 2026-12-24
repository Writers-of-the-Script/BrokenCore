package net.thebrokenscript.brokencore.api.media.sound

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.util.serde.ExtraEndecs

data class FancyEntitySoundData(
    val soundEvent: SoundEvent,
    val source: SoundSource,
    val volume: Float,
    val pitch: Float,
    val looping: Boolean,
    val entityId: Int,
    val persistAcrossDimensions: Boolean = false,
    val effects: AudioEffectChain
) {
    class Packet : EndecPacket<Packet, FancyEntitySoundData>(ENDEC) {
        override val id = BCApi.id("fancy_entity_sound")
        override fun handle(
            data: FancyEntitySoundData,
            cx: PacketHandlerContext
        ) {
            if (!cx.isServerbound) {
                val entity = MC.level?.getEntity(data.entityId) ?: return
                val audio = FancyAudio.play(
                    data.soundEvent,
                    data.source,
                    data.volume,
                    data.pitch,
                    data.looping,
                    entity = entity,
                    persistAcrossDimensions = data.persistAcrossDimensions
                )
                data.effects.forEach {
                    audio.addEffect(it)
                }
            }
        }
    }
    companion object {

        val ENDEC: Endec<FancyEntitySoundData> = StructEndecBuilder.of(
            ExtraEndecs.SOUND_EVENT.fieldOf("event", FancyEntitySoundData::soundEvent),
            Endec.INT.fieldOf("source", {instance -> instance.source.ordinal}),
            Endec.FLOAT.fieldOf("volume", FancyEntitySoundData::volume),
            Endec.FLOAT.fieldOf("pitch", FancyEntitySoundData::pitch),
            Endec.BOOLEAN.fieldOf("looping", FancyEntitySoundData::looping),
            Endec.BOOLEAN.fieldOf("persist", FancyEntitySoundData::persistAcrossDimensions),
            Endec.INT.fieldOf("entity", FancyEntitySoundData::entityId),
            AudioEffectChain.ENDEC.fieldOf("effects", FancyEntitySoundData::effects)
        ) { event, source, volume, pitch, looping, persist, entity, effects ->
            FancyEntitySoundData(
                event, SoundSource.entries[source], volume, pitch, looping, entity, persist, effects
            )
        }
    }
}