package net.thebrokenscript.brokencore.api.media.sound

import net.thebrokenscript.brokencore.api.dsl.bytes
import net.thebrokenscript.brokencore.api.dsl.int
import net.thebrokenscript.brokencore.api.network.endec.ByteArrayDelegateEndec
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffectType
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import kotlin.math.max

class AudioEffectChain : ArrayList<AudioEffect<*>>() {
    companion object {
        val CONVERTER = ByteArrayConverter(0, {
            val entries = mutableListOf<ByteArray>()
            var alignment = run {
                var result = Int.MIN_VALUE
                for (effect in it) {
                    val converter = effect.type.converter
                    result = max(result, converter.sizeInBytes)
                    entries.add(byteArrayOf(effect.type.ordinal.toByte()) + converter.toBytes(effect))
                }
                result + 1
            }
            var array = alignment.bytes()
            entries.forEach { entry ->
                array += ByteArray(alignment) { index ->
                    entry.getOrNull(index) ?: 0
                }
            }
            array
        }) {
            val chain = AudioEffectChain()
            val alignment = it.int(0)
            val sliced = it.sliceArray(4..<it.size)
            repeat(sliced.size / alignment) { index ->
                val index = index * alignment
                val type = AudioEffectType.entries[sliced[index].toInt()]
                val sliced = sliced.sliceArray(index + 1..<index + alignment)
                chain.add(type.fromBytes(sliced))
            }
            chain
        }
        val ENDEC = ByteArrayDelegateEndec(CONVERTER)
    }
}