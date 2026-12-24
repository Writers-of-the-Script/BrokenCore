package net.thebrokenscript.brokencore.impl.debug.gui.components

import com.mojang.serialization.Codec
import net.minecraft.util.StringRepresentable

enum class DebugScreenEntryStatus(val id: String) : StringRepresentable {
    ALWAYS_ON("alwaysOn"), IN_OVERLAY("inOverlay"), NEVER("never");

    override fun getSerializedName(): String = id

    companion object {
        val CODEC: Codec<DebugScreenEntryStatus> = StringRepresentable.fromEnum { entries.toTypedArray() }
    }
}