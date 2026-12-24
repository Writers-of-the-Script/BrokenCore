package net.thebrokenscript.brokencore.api.alert

import io.wispforest.endec.Endec
import io.wispforest.endec.StructEndec
import io.wispforest.endec.impl.StructEndecBuilder

class AlertInfo(val title: String, val message: String) {
    companion object {
        val ENDEC: StructEndec<AlertInfo> = StructEndecBuilder.of(
            Endec.STRING.fieldOf("title", AlertInfo::title),
            Endec.STRING.fieldOf("message", AlertInfo::message),
            ::AlertInfo
        )
    }
}
