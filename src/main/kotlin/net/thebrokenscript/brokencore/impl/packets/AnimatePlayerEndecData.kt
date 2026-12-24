package net.thebrokenscript.brokencore.impl.packets

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import net.thebrokenscript.brokencore.api.util.serde.ExtraEndecs
import java.util.*

class AnimatePlayerEndecData(
    val modID: String,
    val layer: String,
    val playerUUID: UUID,
    val animation: String,
    val loop: Boolean = false,
    val syncCamera: Boolean = false,
    val bodyVisible: Boolean = false
) {
    companion object {
        val ENDEC: Endec<AnimatePlayerEndecData> = StructEndecBuilder.of(
            Endec.STRING.fieldOf("mod_id", AnimatePlayerEndecData::modID),
            Endec.STRING.fieldOf("layer", AnimatePlayerEndecData::layer),
            ExtraEndecs.UUID_ENDEC.fieldOf("playerUUID", AnimatePlayerEndecData::playerUUID),
            Endec.STRING.fieldOf("animation", AnimatePlayerEndecData::animation),
            Endec.BOOLEAN.fieldOf("loop", AnimatePlayerEndecData::loop),
            Endec.BOOLEAN.fieldOf("syncCamera", AnimatePlayerEndecData::syncCamera),
            Endec.BOOLEAN.fieldOf("bodyVisible", AnimatePlayerEndecData::bodyVisible),
            ::AnimatePlayerEndecData
        )
    }
}