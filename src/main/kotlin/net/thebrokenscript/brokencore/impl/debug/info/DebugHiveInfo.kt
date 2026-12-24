package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BeehiveBlockEntity

@JvmRecord
data class DebugHiveInfo(val type: Block, val occupantCount: Int, val honeyLevel: Int, val sedated: Boolean) {
    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugHiveInfo> = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.BLOCK),
            DebugHiveInfo::type,
            ByteBufCodecs.VAR_INT,
            DebugHiveInfo::occupantCount,
            ByteBufCodecs.VAR_INT,
            DebugHiveInfo::honeyLevel,
            ByteBufCodecs.BOOL,
            DebugHiveInfo::sedated,
            ::DebugHiveInfo
        )

        @JvmStatic
        fun pack(beehive: BeehiveBlockEntity): DebugHiveInfo = DebugHiveInfo(
            beehive.blockState.block,
            beehive.occupantCount,
            BeehiveBlockEntity.getHoneyLevel(beehive.blockState),
            beehive.isSedated
        )
    }
}
