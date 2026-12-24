package net.thebrokenscript.brokencore.impl.debug.util

import com.mojang.datafixers.DSL
import com.mojang.datafixers.DataFixer
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Dynamic
import com.mojang.serialization.DynamicOps
import net.minecraft.SharedConstants

class DataFixType(val type: DSL.TypeReference) {
    fun <A> wrapCodec(codec: Codec<A>, dataFixer: DataFixer, defaultVersion: Int): Codec<A> {
        return object : Codec<A> {
            override fun <T> encode(input: A, ops: DynamicOps<T>, prefix: T): DataResult<T> =
                codec.encode(input, ops, prefix).flatMap {
                    ops.mergeToMap(it, ops.createString("DataVersion"), ops.createInt(currentVersion()))
                }

            override fun <T> decode(ops: DynamicOps<T>, input: T): DataResult<Pair<A?, T?>?>? {
                val fromVersion =
                    ops
                        .get(input, "DataVersion")
                        .flatMap(ops::getNumberValue)
                        .map(Number::toInt)
                        .result()
                        .orElse(defaultVersion) as Int

                val dataWithoutVersion = Dynamic<T>(ops, ops.remove(input, "DataVersion"))
                val fixedData = updateToCurrentVersion(dataFixer, dataWithoutVersion, fromVersion)

                return codec.decode(fixedData)
            }
        }
    }

    fun <T> update(fixerUpper: DataFixer, input: Dynamic<T>, fromVersion: Int, toVersion: Int): Dynamic<T> =
        fixerUpper.update<T>(type, input, fromVersion, toVersion)

    fun <T> updateToCurrentVersion(fixerUpper: DataFixer, input: Dynamic<T>, dataVersion: Int): Dynamic<T> =
        update(fixerUpper, input, dataVersion, currentVersion())

    companion object {
        private fun currentVersion() = SharedConstants.getCurrentVersion().dataVersion.version
    }
}