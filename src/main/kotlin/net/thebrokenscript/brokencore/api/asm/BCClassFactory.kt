package net.thebrokenscript.brokencore.api.asm

import net.thebrokenscript.brokencore.api.asm.enums.MethodVisibilityType
import net.thebrokenscript.brokencore.api.asm.visibility.MethodVisibility
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Opcodes.ACC_PUBLIC
import org.objectweb.asm.Opcodes.RETURN
import java.io.File
import kotlin.reflect.KClass


class BCClassFactory(val qualifiedName: String, version: Int = Opcodes.V21) : ClassWriter(COMPUTE_FRAMES) {

    init {
        visit(version, ACC_PUBLIC, qualifiedName.replace('.', '/'), null, "java/lang/Object", null)
        val constructor: MethodVisitor = visitMethod(ACC_PUBLIC, "<init>", "()V", null, null)
        constructor.visitCode()
        constructor.visitVarInsn(Opcodes.ALOAD, 0)
        constructor.visitMethodInsn(
            Opcodes.INVOKESPECIAL,
            "java/lang/Object",
            "<init>",
            "()V",
            false
        )
        constructor.visitInsn(RETURN)
        constructor.visitMaxs(0, 0)
        constructor.visitEnd()
    }

    fun method(visibility: MethodVisibility, name: String, returnType: KClass<*>, vararg params: KClass<*>, init: BCMethodFactory.() -> Unit) {
        val mv = BCMethodFactory(this, visibility, name, returnType, *params)

        mv.visitCode()
        mv.init()
        mv.visitMaxs(0, 0)
        mv.visitEnd()
    }

    fun method(name: String, returnType: KClass<*>, vararg params: KClass<*>, init: BCMethodFactory.() -> Unit) =
        method(MethodVisibility(listOf(MethodVisibilityType.PUBLIC)), name, returnType, *params, init = init)


    fun create(): Class<*> {
        visitEnd()
        val a = File("/home/shadowmaste435/IdeaProjects/Experiments/Test.class")
        if (!a.exists()) a.createNewFile()
        a.writeBytes(toByteArray())
        return ByteArrayClassLoader().defineClass(toByteArray())
    }
    fun instantiate(): Pair<Class<*>, *> {
        val clazz = create()
        return clazz to clazz.getDeclaredConstructor().newInstance()
    }

    private inner class ByteArrayClassLoader : ClassLoader() {
        fun defineClass(b: ByteArray) = defineClass(qualifiedName, b, 0, b.size)
    }



}