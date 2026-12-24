package net.thebrokenscript.brokencore.api.util.reflect

import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.reflect.AsmHelper.ClassNode
import net.thebrokenscript.brokencore.api.util.reflect.AsmHelper.typeOf
import java.nio.file.Files
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes


/**
 * Scan for all classes with a given [superClass] in the specified [classLoader],
 * returning a list of all the matched class names.
 *
 * It by default respects the [SideOnly] annotation, however, this behavior can be
 * configured with the [respectSide] argument.
 *
 * The class loader is inferred from the caller class (via a [StackWalker]) by default.
 */
fun findClassesWithDirectInterfaceImpl(
    superClass: Class<*>,
    respectSide: Boolean = true,
    classLoader: ClassLoader = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).callerClass.classLoader
): List<String> {
    val currentSide = PlatformUtil.getSide()
    val clazzType = typeOf(superClass)

    val roots =
        PlatformUtil.findClasspathResources(classLoader)
            ?: throw IllegalStateException("Root path for class loader ${classLoader.name} not found")

    val result = mutableListOf<String>()

    roots.flatMap { Files.walk(it) }.filter { it.extension == "class" && it.isRegularFile() }.forEach {
        val cn = ClassNode(it.readBytes())
        if (cn.directlyImplementsInterface(clazzType)) {
            try {
                val className = cn.name.replace('/', '.')
                val clazz = Class.forName(className, false, classLoader)

                if (respectSide && clazz.isAnnotationPresent(SideOnly::class.java)) {
                    if (!clazz.getAnnotation(SideOnly::class.java).side.isCompatible(currentSide)) return@forEach
                }

                result += className
            } catch (e: ClassNotFoundException) {
                throw RuntimeException(
                    "Failed to scan for class ${cn.name} with direct interface impl of ${clazzType.className}", e
                )
            }
        }
    }

    return result.toList()
}