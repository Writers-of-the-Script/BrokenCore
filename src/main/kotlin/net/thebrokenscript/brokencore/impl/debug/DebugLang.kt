package net.thebrokenscript.brokencore.impl.debug

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.util.LangUtil
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.registry.BCReg

@ForceRuntimeInit
object DebugLang {
    // Menus

    val OVERLAY_CONFIG_TITLE = lang("$$.debug.options.overlay_config.title", "Debug Options")
    val RENDERER_CONFIG_TITLE = lang("$$.debug.options.renderer_config.title", "Debug Renderers")

    // Input

    val SEARCH = lang("$$.debug.options.search", "§7§oSearch...")

    // Categories

    val CATEGORY_TEXT = lang("$$.debug.options.category.text", "Debug Screen Text")

    // Overlay statuses

    val DEBUG_ALWAYS = lang("$$.debug.entry_status.overlay.always", "Always")
    val DEBUG_IN_F3 = lang("$$.debug.entry_status.overlay.in_f3", "In Overlay")
    val DEBUG_NEVER = lang("$$.debug.entry_status.overlay.never", "Never")

    val DEBUG_ALWAYS_DESC = lang("$$.debug.entry_status.overlay.always.desc", "%s: Currently always on")
    val DEBUG_IN_F3_DESC = lang("$$.debug.entry_status.overlay.in_f3.desc", "%s: Currently only in debug overlay")
    val DEBUG_NEVER_DESC = lang("$$.debug.entry_status.overlay.never.desc", "%s: Currently off")

    // Boolean statuses

    val ITEM_ON = lang("$$.debug.entry_status.bool.on", "On")
    val ITEM_OFF = lang("$$.debug.entry_status.bool.off", "Off")

    val ITEM_ON_DESC = lang("$$.debug.entry_status.bool.on.desc", "%s: Currently on")
    val ITEM_OFF_DESC = lang("$$.debug.entry_status.bool.off.desc", "%s: Currently off")

    // Text statuses

    val TEXT_OFF = lang("$$.debug.entry_status.text.off", "Off")
    val TEXT_FOR_SEL = lang("$$.debug.entry_status.for_selected", "For Selected")
    val TEXT_FOR_ALL = lang("$$.debug.entry_status.text.for_all", "For All")

    val TEXT_OFF_DESC = lang("$$.debug.entry_status.text.off.desc", "%s: Currently off")
    val TEXT_FOR_SEL_DESC = lang("$$.debug.entry_status.text.for_selected.desc", "%s: Currently only for selected mobs")
    val TEXT_FOR_ALL_DESC = lang("$$.debug.entry_status.text.for_all.desc", "%s: Currently always on")

    // Profiles

    val PROFILE_DEFAULT = lang("$$.debug.options.profile.default", "Default profile")

    // Screen overlay profiles

    val SCREEN_PROFILE_DEFAULT = lang("$$.debug.options.screen_profile.default", "Default profile")
    val SCREEN_PROFILE_PERFORMANCE = lang("$$.debug.options.screen_profile.performance", "Performance profile")

    // Misc

    val WARNING = lang(
        "$$.debug.options.warning",
        "These options are for testing purposes only. They may slow down your computer, crash the game, or eat your pet rock."
    )

    val OPTION_NOT_ALLOWED = lang("$$.debug.options.notAllowed.tooltip", "Not visible when debug info is reduced.")

    init {
        for ((_, opt) in DebugOptions.allStandalone) {
            lang("debug.option_entry.${BCApi.MOD_ID}.${opt.name}", LangUtil.toEnglishName(opt.name))
        }

        for ((_, opt) in DebugOptions.allGroups) {
            lang("debug.option_entry.${BCApi.MOD_ID}.${opt.name}", LangUtil.toEnglishName(opt.name))
            lang("debug.option_entry.${BCApi.MOD_ID}.${opt.name}.enabled", "Enabled")

            for ((name, opt) in opt.children) {
                lang("debug.option_entry.${BCApi.MOD_ID}.${opt.name}", LangUtil.toEnglishName(name))
            }

            for ((name, opt) in opt.texts) {
                lang("debug.option_entry.${BCApi.MOD_ID}.${opt.name}", LangUtil.toEnglishName(name))
            }
        }
    }

    private fun lang(key: String, value: String): MutableComponent = if (PlatformUtil.isDataGen()) BCReg.data.lang.set(
        key.replace("$$", BCApi.MOD_ID), value
    ) else Component.translatable(key.replace("$$", BCApi.MOD_ID))
}