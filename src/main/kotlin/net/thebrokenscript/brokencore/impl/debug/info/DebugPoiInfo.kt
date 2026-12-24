package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.entity.ai.village.poi.PoiRecord

@JvmRecord
data class DebugPoiInfo(val pos: BlockPos, val poiType: String, val freeTicketCount: Int) {
    @Suppress("DEPRECATION", "unused")
    constructor(record: PoiRecord) : this(record.pos, record.poiType.registeredName, record.freeTickets)

    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugPoiInfo> = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            DebugPoiInfo::pos,
            ByteBufCodecs.STRING_UTF8,
            DebugPoiInfo::poiType,
            ByteBufCodecs.VAR_INT,
            DebugPoiInfo::freeTicketCount,
            ::DebugPoiInfo
        )
    }
}
