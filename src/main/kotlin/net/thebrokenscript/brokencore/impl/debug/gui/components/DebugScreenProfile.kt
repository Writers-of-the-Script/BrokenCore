package net.thebrokenscript.brokencore.impl.debug.gui.components

import com.mojang.serialization.Codec
import net.minecraft.network.chat.Component
import net.minecraft.util.StringRepresentable
import net.thebrokenscript.brokencore.impl.debug.DebugLang


enum class DebugScreenProfile(val id: String, val display: () -> Component) : StringRepresentable {
    DEFAULT("default", DebugLang::SCREEN_PROFILE_DEFAULT),
    PERFORMANCE("performance", DebugLang::SCREEN_PROFILE_PERFORMANCE);

    override fun getSerializedName() = this.id

    companion object {
        val CODEC: Codec<DebugScreenProfile> = StringRepresentable.fromEnum { entries.toTypedArray() }
    }
}