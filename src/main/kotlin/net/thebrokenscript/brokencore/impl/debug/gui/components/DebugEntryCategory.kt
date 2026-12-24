package net.thebrokenscript.brokencore.impl.debug.gui.components

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.impl.debug.DebugLang

@JvmRecord
data class DebugEntryCategory(val label: Component, val sortKey: Float) {
    companion object {
        val SCREEN_TEXT =
            DebugEntryCategory(
                DebugLang.CATEGORY_TEXT.copy().withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE),
                1.0f
            )
    }
}