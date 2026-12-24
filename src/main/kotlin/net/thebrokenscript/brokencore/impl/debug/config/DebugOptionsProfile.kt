package net.thebrokenscript.brokencore.impl.debug.config

import com.mojang.serialization.Codec
import net.minecraft.network.chat.Component
import net.minecraft.util.StringRepresentable
import net.thebrokenscript.brokencore.impl.debug.DebugLang


enum class DebugOptionsProfile(
    val id: String,
    val display: () -> Component,
    val options: Map<DebugOption, Boolean>,
    val statuses: Map<DebugTextOption, DebugTextStatus>
) : StringRepresentable {
    DEFAULT("default", DebugLang::PROFILE_DEFAULT, mapOf(), mapOf());

    fun set() {
        DebugOptions.reset()

        for ((option, value) in options) option.enabled = value
        for ((option, value) in statuses) option.status = value
    }

    override fun getSerializedName() = this.id

    companion object {
        val CODEC: Codec<DebugOptionsProfile> = StringRepresentable.fromEnum { entries.toTypedArray() }
    }
}