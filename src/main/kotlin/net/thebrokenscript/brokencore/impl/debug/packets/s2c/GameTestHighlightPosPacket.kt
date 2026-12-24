package net.thebrokenscript.brokencore.impl.debug.packets.s2c

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.network.StreamCodecPacket
import net.thebrokenscript.brokencore.impl.debug.info.GameTestHighlightPos
import net.thebrokenscript.brokencore.impl.debug.renderer.GameTestBlockHighlightRenderer

class GameTestHighlightPosPacket :
    StreamCodecPacket<GameTestHighlightPosPacket, GameTestHighlightPos>(GameTestHighlightPos.STREAM_CODEC) {
    override fun handle(data: GameTestHighlightPos, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            GameTestBlockHighlightRenderer.highlightPos(data.absolutePos, data.relativePos)
        }
    }

    override val id: ResourceLocation = BCApi.id("game_test/highlight_pos")
}