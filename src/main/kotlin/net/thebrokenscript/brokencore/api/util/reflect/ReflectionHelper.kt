package net.thebrokenscript.brokencore.api.util.reflect

import net.thebrokenscript.brokencore.api.util.allIndexed
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import kotlin.reflect.KClass
import kotlin.reflect.KClassifier
import kotlin.reflect.KParameter
import kotlin.reflect.full.createType
import kotlin.reflect.full.isSubtypeOf

fun ClassNode.hasAnnotation(annotationType: Type) =
    visibleAnnotations?.any { it.desc == annotationType.descriptor } == true

fun ClassNode.directlyImplementsInterface(clazz: Type) = interfaces?.any {
    it == clazz.internalName
} == true

fun KParameter.isType(clazz: KClassifier) = type.classifier == clazz || type.isSubtypeOf(clazz.createType())
inline fun <reified T> KParameter.isType() = type.classifier == T::class || type.isSubtypeOf(T::class.createType())

fun KClass<*>.findConstructor(vararg args: KClassifier) = constructors.firstOrNull {
    it.parameters.size == args.size && args.allIndexed { i, arg ->
        it.parameters[i].isType(arg)
    }
}
