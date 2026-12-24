package net.thebrokenscript.brokencore.api.util.data

class ByteArrayConverter<T>(
    val sizeInBytes: Int,
    private val encoder: (T) -> ByteArray,
    private val decoder: (ByteArray) -> T,
) {
    @Suppress("UNCHECKED_CAST")
    fun toBytes(value: Any) = encoder(value as? T ?: throw RuntimeException("Invalid type"))
    fun fromBytes(value: ByteArray) = decoder(value)
}
