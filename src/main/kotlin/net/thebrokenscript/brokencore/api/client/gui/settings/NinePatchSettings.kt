package net.thebrokenscript.brokencore.api.client.gui.settings

data class NinePatchSettings(val l: Int, val r: Int, val t: Int, val b: Int, val w: Int, val h: Int) {
    constructor(h: Int, v: Int, width: Int, height: Int) : this(h, h, v, v, width, height)
    constructor(padding: Int, width: Int, height: Int) : this(padding, padding, padding, padding, width, height)
    companion object {
        val NONE = NinePatchSettings(0,0,0,0,0,0)
    }
}