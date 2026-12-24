package net.thebrokenscript.brokencore.api.util

private class NotMadeHereException: IllegalArgumentException("FUCK!!!!! I MUST SPEND 300 HOURS DOING IT MYSELF!!!!!!!")

private fun buy(shadowmaster435: Boolean): API {
    if (shadowmaster435) throw NotMadeHereException()
    else {
        println("Damn this is a cool api I cant believe its free and open source")
        return API()
    }
}
private class API