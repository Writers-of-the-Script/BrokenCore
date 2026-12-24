package net.thebrokenscript.brokencore.api.util.reflect

object ReflectWrapper {
    @JvmStatic
    @JvmOverloads
    fun <T : Annotation> forceInitClasses(
        annotationClass: Class<T>,
        classLoader: ClassLoader = annotationClass.classLoader
    ) {
        findClassesWithAnnotation(annotationClass, respectSide = true, classLoader = classLoader).forEach {
            Class.forName(it, true, classLoader)
        }
    }

    @JvmStatic
    @JvmOverloads
    fun <T> forceInitDirectInterfaceInheritors(
        interfaceClass: Class<T>,
        classLoader: ClassLoader = interfaceClass.classLoader
    ) {
        findClassesWithDirectInterfaceImpl(interfaceClass, respectSide = true, classLoader = classLoader).forEach {
            Class.forName(it, true, classLoader)
        }
    }
}