package net.thebrokenscript.brokencore.api.client.level

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder

data class FakeTimeOfDayInfo(val time: Float, val enabled: Boolean) {
    companion object {
        val ENDEC: Endec<FakeTimeOfDayInfo> = StructEndecBuilder.of(
            Endec.FLOAT.fieldOf("time", FakeTimeOfDayInfo::time),
            Endec.BOOLEAN.fieldOf("enabled", FakeTimeOfDayInfo::enabled),
            ::FakeTimeOfDayInfo
        )
    }
}
