package net.thebrokenscript.brokencore.api.util.reflect

import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import kotlin.reflect.KClass

object AsmHelper {
    @JvmStatic
    fun ClassNode(bytes: ByteArray, flags: Int = 0): ClassNode {
        val cn = ClassNode()
        ClassReader(bytes).accept(cn, flags)
        return cn
    }

    @JvmStatic
    fun ClassNode.toByteArray(flags: Int = 0): ByteArray {
        val w = ClassWriter(flags)
        this.accept(w)
        return w.toByteArray()
    }

    @JvmStatic
    inline fun <reified T> typeOf(): Type {
        return Type.getType(T::class.java)
    }

    @JvmStatic
    fun typeOf(clazz: KClass<*>): Type {
        return Type.getType(clazz.java)
    }

    @JvmStatic
    fun typeOf(clazz: Class<*>): Type {
        return Type.getType(clazz)
    }
}