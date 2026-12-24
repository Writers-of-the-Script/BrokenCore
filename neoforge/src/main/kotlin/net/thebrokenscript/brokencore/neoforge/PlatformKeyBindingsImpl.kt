package net.thebrokenscript.brokencore.neoforge

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.platform.PlatformKeyBindings
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.registry.BCReg
import org.lwjgl.glfw.GLFW

@SideOnly(Side.CLIENT)
class PlatformKeyBindingsImpl : PlatformKeyBindings {
    override val openCutsceneEditor: Lazy<KeyMapping>
        get() = OPEN_CUTSCENE_EDITOR

    override val keyDebugModifier: Lazy<KeyMapping> get() = KEY_DEBUG_MODIFIER
    override val keyDebugFpsCharts: Lazy<KeyMapping> get() = KEY_DEBUG_FPS_CHARTS
    override val keyDebugNetworkCharts: Lazy<KeyMapping> get() = KEY_DEBUG_NETWORK_CHARTS
    override val keyDebugDebugOptions: Lazy<KeyMapping> get() = KEY_DEBUG_DEBUG_OPTIONS
    override val keyDebugOverlayOptions: Lazy<KeyMapping> get() = KEY_DEBUG_OVERLAY_OPTIONS

    override fun addLang() {
        BCReg.data.lang[CATEGORY] = "BrokenCore - Editors"
        BCReg.data.lang[OPEN_CUTSCENE_EDITOR_NAME] = "Open Cutscene Editor"
    }

    companion object {
        const val CATEGORY = "keys.${BCApi.MOD_ID}.editor"
        const val OPEN_CUTSCENE_EDITOR_NAME = "key.${BCApi.MOD_ID}.editor.cutscene"
        const val KEY_DEBUG_MODIFIER_NAME = "key.${BCApi.MOD_ID}.editor.debug_modifier"
        const val KEY_DEBUG_FPS_CHARTS_NAME = "key.${BCApi.MOD_ID}.editor.debug_fps_charts"
        const val KEY_DEBUG_NETWORK_CHARTS_NAME = "key.${BCApi.MOD_ID}.editor.debug_network_charts"
        const val KEY_DEBUG_DEBUG_OPTIONS_NAME = "key.${BCApi.MOD_ID}.editor.debug_debug_options"
        const val KEY_DEBUG_OVERLAY_OPTIONS_NAME = "key.${BCApi.MOD_ID}.editor.debug_overlay_options"

        val OPEN_CUTSCENE_EDITOR = lazy {
            KeyMapping(OPEN_CUTSCENE_EDITOR_NAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, CATEGORY)
        }

        val KEY_DEBUG_MODIFIER = lazy {
            KeyMapping(KEY_DEBUG_MODIFIER_NAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_DECIMAL, CATEGORY)
        }

        val KEY_DEBUG_FPS_CHARTS = lazy {
            KeyMapping(KEY_DEBUG_FPS_CHARTS_NAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_2, CATEGORY)
        }

        val KEY_DEBUG_NETWORK_CHARTS = lazy {
            KeyMapping(KEY_DEBUG_NETWORK_CHARTS_NAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_3, CATEGORY)
        }

        val KEY_DEBUG_DEBUG_OPTIONS = lazy {
            KeyMapping(KEY_DEBUG_DEBUG_OPTIONS_NAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F6, CATEGORY)
        }

        val KEY_DEBUG_OVERLAY_OPTIONS = lazy {
            KeyMapping(KEY_DEBUG_OVERLAY_OPTIONS_NAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, CATEGORY)
        }
    }
}

@EventBusSubscriber(Dist.CLIENT)
object KeyBindingsEvents {
    @JvmStatic
    @SubscribeEvent
    fun registerBindings(event: RegisterKeyMappingsEvent) {
        event.register(PlatformKeyBindingsImpl.OPEN_CUTSCENE_EDITOR.value)
        event.register(PlatformKeyBindingsImpl.KEY_DEBUG_MODIFIER.value)
        event.register(PlatformKeyBindingsImpl.KEY_DEBUG_FPS_CHARTS.value)
        event.register(PlatformKeyBindingsImpl.KEY_DEBUG_NETWORK_CHARTS.value)
        event.register(PlatformKeyBindingsImpl.KEY_DEBUG_DEBUG_OPTIONS.value)
        event.register(PlatformKeyBindingsImpl.KEY_DEBUG_OVERLAY_OPTIONS.value)
    }
}
