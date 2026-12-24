package net.thebrokenscript.brokencore.api.util.serde

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import net.minecraft.resources.ResourceLocation

/**
 * An adapter for serializing a [ResourceLocation] with [kotlinx.serialization].
 */
object ResourceLocationSerializer : KSerializer<ResourceLocation> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(
        ResourceLocation::class.qualifiedName!!, PrimitiveKind.STRING
    )

    override fun serialize(encoder: Encoder, value: ResourceLocation) = encoder.encodeString(value.toString())
    override fun deserialize(decoder: Decoder): ResourceLocation = ResourceLocation.parse(decoder.decodeString())
}