package net.thebrokenscript.brokencore.api.registry

import net.thebrokenscript.brokencore.api.util.reflect.findClassesWithAnnotation
import net.thebrokenscript.brokencore.impl.SoundCategory

abstract class SoundCategoryRegistry {
    init {
        instances.add(this)
    }

    fun initFields() {
        this::class.java.declaredFields.forEach { field ->
            field.get(this)
        }
    }

    companion object {
        private val instances = mutableListOf<SoundCategoryRegistry>()

        @JvmStatic
        fun initAll(
            classLoader: ClassLoader = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).callerClass.classLoader
        ) {
            findClassesWithAnnotation(SoundCategory::class.java, respectSide = false, classLoader = classLoader)
                .forEach { Class.forName(it, true, classLoader) }
            instances.forEach { it.initFields() }
        }
    }
}