package net.thebrokenscript.brokencore.api.util.reflect

import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.reflect.AsmHelper.ClassNode
import net.thebrokenscript.brokencore.api.util.reflect.AsmHelper.typeOf
import java.nio.file.Files
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes


/**
 * Scan for all classes with a given [annotation] in the specified [classLoader],
 * returning a list of all the matched class names.
 *
 * It by default respects the [SideOnly] annotation, however, this behavior can be
 * configured with the [respectSide] argument.
 *
 * The class loader is inferred from the caller class (via a [StackWalker]) by default.
 */
fun findClassesWithAnnotation(
    annotation: Class<out Annotation>,
    respectSide: Boolean = true,
    classLoader: ClassLoader = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).callerClass.classLoader
): List<String> {
    val currentSide = PlatformUtil.getSide()
    val annotationType = typeOf(annotation)
    val sideOnlyDesc = typeOf(SideOnly::class.java).descriptor

    val roots =
        PlatformUtil.findClasspathResources(classLoader)
            ?: throw IllegalStateException("Root path for class loader ${classLoader.name} not found")

    val result = mutableListOf<String>()

    roots.flatMap { Files.walk(it) }.filter { it.extension == "class" && it.isRegularFile() }.forEach {
        val cn = ClassNode(it.readBytes())

        if (!cn.hasAnnotation(annotationType)) return@forEach

        if (respectSide) {
            val sideNode = cn.visibleAnnotations?.firstOrNull { a -> a.desc == sideOnlyDesc }
            if (sideNode != null) {
                val values = sideNode.values ?: emptyList()
                val idx = values.indexOf("side")
                val sideName = (values[idx + 1] as Array<*>)[1] as String
                if (!Side.valueOf(sideName).isCompatible(currentSide)) return@forEach
            }
        }

        result += cn.name.replace('/', '.')
    }

    return result.toList()
}