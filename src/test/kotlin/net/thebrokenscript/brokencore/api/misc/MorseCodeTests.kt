package net.thebrokenscript.brokencore.api.misc

import net.thebrokenscript.brokencore.api.util.MorseCode
import kotlin.test.Test
import kotlin.test.assertEquals

class MorseCodeTests {
    @Test
    fun checkAllChars() {
        // expected output translated by https://codigomorse.org/en

        val input = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_-,;:!¡?¿.'\"()@/&+=$ !"
        val output =
            ".- -... -.-. -.. . ..-. --. .... .. .--- -.- .-.. -- -. --- .--. --.- .-. ... - ..- ...- .-- -..- -.-- --.. .- -... -.-. -.. . ..-. --. .... .. .--- -.- .-.. -- -. --- .--. --.- .-. ... - ..- ...- .-- -..- -.-- --.. ----- .---- ..--- ...-- ....- ..... -.... --... ---.. ----. ..--.- -....- --..-- -.-.-. ---... -.-.-- --...- ..--.. ..-.- .-.-.- .----. .-..-. -.--. -.--.- .--.-. -..-. .-... .-.-. -...- ...-..- / -.-.--"

        assertEquals(output, MorseCode.translate(input))
    }
}