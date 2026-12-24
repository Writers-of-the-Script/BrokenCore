package net.thebrokenscript.brokencore.api.util.reflect

/**
 * Forces all classes annotated with the given annotation to be
 * initialized by the specified class loader.
 *
 * The class loader is inferred from the caller class (via a
 * [StackWalker]) by default.
 *
 * It will respect the side via the [net.thebrokenscript.brokencore.api.util.SideOnly] annotation.
 */
inline fun <reified T : Annotation> forceInitializeClasses(
    classLoader: ClassLoader = T::class.java.classLoader
) = findClassesWithAnnotation(T::class.java, respectSide = true, classLoader = classLoader).forEach {
    Class.forName(it, true, classLoader)
}

inline fun <reified T> forceInitDirectInterfaceInheritors(
    classLoader: ClassLoader = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).callerClass.classLoader
) = findClassesWithDirectInterfaceImpl(T::class.java, respectSide = true, classLoader = classLoader).forEach {
    Class.forName(it, true, classLoader)
}
