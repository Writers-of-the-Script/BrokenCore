package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.client.resources.language.I18n
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.alert.AlertInfo
import net.thebrokenscript.brokencore.api.alert.AlertWindow
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore

class OpenAlertPopupPacket : EndecPacket<OpenAlertPopupPacket, AlertInfo>(AlertInfo.ENDEC) {
    override val id: ResourceLocation = BrokenCore.id("open_alert_popup")

    fun of(title: String, message: String): OpenAlertPopupPacket = of(AlertInfo(title, message))

    override fun handle(data: AlertInfo, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            val title = if (I18n.exists(data.title)) I18n.get(data.title) else data.title
            val message = if (I18n.exists(data.message)) I18n.get(data.message) else data.message

            AlertWindow(title, message).show()
        }
    }
}
