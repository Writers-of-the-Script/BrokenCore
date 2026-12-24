package net.thebrokenscript.brokencore.api.platform

import net.minecraft.client.KeyMapping
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import java.util.*

@SideOnly(Side.CLIENT)
interface PlatformKeyBindings {
    val openCutsceneEditor: Lazy<KeyMapping>
    val keyDebugModifier: Lazy<KeyMapping>
    val keyDebugFpsCharts: Lazy<KeyMapping>
    val keyDebugNetworkCharts: Lazy<KeyMapping>
    val keyDebugDebugOptions: Lazy<KeyMapping>
    val keyDebugOverlayOptions: Lazy<KeyMapping>

    fun addLang()

    companion object : PlatformKeyBindings by ServiceLoader.load(PlatformKeyBindings::class.java).first()
}
