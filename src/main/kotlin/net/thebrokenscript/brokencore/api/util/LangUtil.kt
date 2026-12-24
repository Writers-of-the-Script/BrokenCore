package net.thebrokenscript.brokencore.api.util

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import org.apache.commons.lang3.StringUtils


object LangUtil {
    const val NORMAL_CHARS: String =  /* lowercase */"abcdefghijklmn\u00F1opqrstuvwxyz" +  /* uppercase */
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +  /*  numbers  */
            "0123456789" +  /*  special  */
            "_,;.?!/\\'"

    const val UPSIDE_DOWN_CHARS: String =  /* lowercase */
        "\u0250q\u0254p\u01DD\u025Fb\u0265\u0131\u0638\u029E\u05DF\u026Fuuodb\u0279s\u0287n\u028C\u028Dx\u028Ez" +  /* uppercase */
                "\u2C6F\u15FA\u0186\u15E1\u018E\u2132\u2141HI\u017F\u029E\uA780WNO\u0500\u1F49\u1D1AS\u27D8\u2229\u039BMX\u028EZ" +  /*  numbers  */
                "0\u0196\u1105\u0190\u3123\u03DB9\u312586" +  /*  special  */
                "\u203E'\u061B\u02D9\u00BF\u00A1/\\,"

    init {
        @Suppress("KotlinConstantConditions") if (NORMAL_CHARS.length != UPSIDE_DOWN_CHARS.length) {
            throw AssertionError("Char maps do not match in length!");
        }
    }

    fun toUpsideDown(normal: String): String {
        val ud = CharArray(normal.length)
        var i = 0

        while (i < normal.length) {
            var c = normal[i]

            if (c == '%') {
                var fmtArg = ""

                while (Character.isDigit(c) || c == '%' || c == '$' || c == 's' || c == 'd') { // TODO this is a bit lazy
                    fmtArg += c
                    i++
                    c = if (i == normal.length) 0.toChar() else normal[i]
                }

                i--

                for (j in 0..<fmtArg.length) {
                    ud[normal.length - 1 - i + j] = fmtArg[j]
                }

                i++
                continue
            }

            val lookup = NORMAL_CHARS.indexOf(c)

            if (lookup >= 0) {
                c = UPSIDE_DOWN_CHARS[lookup]
            }

            ud[normal.length - 1 - i] = c
            i++
        }

        return String(ud)
    }

    fun toEnglishName(internalName: String) =
        internalName.lowercase().split("_".toRegex()).dropLastWhile { it.isEmpty() }
            .joinToString(" ", transform = StringUtils::capitalize)

    fun getAutomaticName(id: ResourceLocation) = toEnglishName(id.path)

    @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
    fun <T> getAutomaticName(sup: () -> T, registry: ResourceKey<Registry<T>>) =
        getAutomaticName(RegistryUtil.getRegistry(registry)!!.getKey(sup())!!)
}