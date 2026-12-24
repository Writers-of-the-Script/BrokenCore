package net.thebrokenscript.brokencore.impl.packets

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import net.thebrokenscript.brokencore.api.util.serde.ExtraEndecs
import java.util.*

class StopPlayerAnimEndecData(val playerUUID: UUID) {
    companion object {
        val ENDEC: Endec<StopPlayerAnimEndecData> = StructEndecBuilder.of(
            ExtraEndecs.UUID_ENDEC.fieldOf("playerUUID", StopPlayerAnimEndecData::playerUUID),
            ::StopPlayerAnimEndecData
        )
    }
}