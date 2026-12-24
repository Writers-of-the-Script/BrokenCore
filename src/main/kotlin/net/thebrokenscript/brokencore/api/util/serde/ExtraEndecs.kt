package net.thebrokenscript.brokencore.api.util.serde

import com.mojang.datafixers.util.Function3
import com.mojang.datafixers.util.Function4
import io.wispforest.endec.Endec
import io.wispforest.owo.serialization.CodecUtils.toEndec
import io.wispforest.owo.serialization.endec.MinecraftEndecs
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.sounds.SoundEvent
import org.joml.Vector3d
import org.joml.Vector4f
import java.util.*
import java.util.function.Function

object ExtraEndecs {
    @JvmField
    val VECTOR3D: Endec<Vector3d> =
        vectorEndec("Vector3d", Endec.DOUBLE, ::Vector3d, { it.x() }, { it.y() }, { it.z() })

    @JvmField
    val COMPOUND_TAG: Endec<CompoundTag> = toEndec(CompoundTag.CODEC)

    @JvmField
    val VECTOR4F: Endec<Vector4f> =
        vectorEndec("Vector4f", Endec.FLOAT, ::Vector4f, { it.x() }, { it.y() }, { it.z() }, { it.w() })

    @JvmField
    val SOUND_EVENT: Endec<SoundEvent> = toEndec(SoundEvent.DIRECT_CODEC, SoundEvent.DIRECT_STREAM_CODEC)

    @JvmField
    val UUID_ENDEC: Endec<UUID> = Endec.STRING.xmap(UUID::fromString, UUID::toString)

    @JvmField
    val BLOCK_POS_LIST: Endec<WrappedBlockPosList> =
        MinecraftEndecs.BLOCK_POS.setOf().xmap({ it.toMutableSet() }, { it })
            .xmap(::WrappedBlockPosList, WrappedBlockPosList::entries)

    @JvmField
    val UUID_SET: Endec<WrappedUUIDSet> =
        UUID_ENDEC.setOf().xmap({ it.toMutableSet() }, { it }).xmap(::WrappedUUIDSet, WrappedUUIDSet::entries)

    @Suppress("SameParameterValue")
    private fun <C, V> vectorEndec(
        name: String,
        componentEndec: Endec<C>,
        constructor: Function3<C, C, C, V>,
        xGetter: Function<V, C>,
        yGetter: Function<V, C>,
        zGetter: Function<V, C>
    ): Endec<V> {
        return componentEndec.listOf().validate {
            check(it.size == 3) { "$name array must have three elements" }
        }.xmap<V>(
            { components -> constructor.apply(components[0], components[1], components[2]) },
            { vector -> listOf<C>(xGetter.apply(vector), yGetter.apply(vector), zGetter.apply(vector)) })
    }

    @Suppress("SameParameterValue")
    private fun <C, V> vectorEndec(
        name: String,
        componentEndec: Endec<C>,
        constructor: Function4<C, C, C, C, V>,
        xGetter: Function<V, C>,
        yGetter: Function<V, C>,
        zGetter: Function<V, C>,
        wGetter: Function<V, C>
    ): Endec<V> = componentEndec.listOf().validate { check(it.size == 4) { "$name array must have four elements" } }
        .xmap(
            { components -> constructor.apply(components[0], components[1], components[2], components[3]) },
            { vector ->
                listOf<C>(
                    xGetter.apply(vector), yGetter.apply(vector), zGetter.apply(vector), wGetter.apply(vector)
                )
            })
}

class WrappedBlockPosList(var entries: MutableSet<BlockPos>)
class WrappedUUIDSet(var entries: MutableSet<UUID>)
