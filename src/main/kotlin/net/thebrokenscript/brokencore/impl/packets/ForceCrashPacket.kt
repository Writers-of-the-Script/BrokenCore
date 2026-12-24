package net.thebrokenscript.brokencore.impl.packets

import com.mojang.blaze3d.Blaze3D
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.network.ActionPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.config.BCConfigs

class ForceCrashPacket : ActionPacket<ForceCrashPacket>() {
    override val id: ResourceLocation = BrokenCore.id("force_crash")

    override fun handle(cx: PacketHandlerContext) {
        if (!cx.isClientbound) return
        if (BCConfigs.client.disableCrashes) return

        cx.enqueueWork {
            Blaze3D.youJustLostTheGame()
        }
    }
}
