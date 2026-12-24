package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.client.level.FakeTimeOfDay
import net.thebrokenscript.brokencore.api.client.level.FakeTimeOfDayInfo
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore

class FakeTimeOfDayPacket : EndecPacket<FakeTimeOfDayPacket, FakeTimeOfDayInfo>(FakeTimeOfDayInfo.ENDEC) {
    override val id: ResourceLocation = BrokenCore.id("fake_time_of_day")

    fun of(time: Number, enabled: Boolean) = of(FakeTimeOfDayInfo(time.toFloat(), enabled))

    override fun handle(data: FakeTimeOfDayInfo, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            if (cx.player?.level()?.dimension() == Level.OVERWORLD) {
                FakeTimeOfDay.apply(data)
            }
        }
    }
}
