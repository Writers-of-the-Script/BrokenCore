package net.thebrokenscript.brokencore.api.asm

import net.thebrokenscript.brokencore.api.asm.util.Param
import net.thebrokenscript.brokencore.api.asm.visibility.MethodVisibility
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Handle
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Opcodes.*
import org.objectweb.asm.Type
import org.objectweb.asm.commons.InstructionAdapter
import org.objectweb.asm.commons.LocalVariablesSorter
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KProperty
import kotlin.reflect.jvm.javaField
import kotlin.reflect.jvm.javaMethod

class BCMethodFactory(
    classWriter: ClassWriter,
    val visibility: MethodVisibility,
    val methodName: String,
    val returnType: KClass<*>,
    vararg val paramTypes: KClass<*>
) : MethodVisitor(ASM9) {
    private val desc: String
    private val locals = mutableListOf<String>()

    init {
        val typeName = StringBuilder("(")
        paramTypes.forEach {
            typeName.append(it.internalName())
        }
        typeName.append(")").append(returnType.internalName())
        desc = typeName.toString()
        mv = classWriter.visitMethod(
            visibility.toFlags(),
            methodName,
            typeName.toString(),
            null,
            null
        )
    }

    private val flags = visibility.toFlags()
    private val sorter = LocalVariablesSorter(flags, desc, mv)
    private val adapter = InstructionAdapter(mv)

    /**
     * Doesnt work on local variables
     */
    fun getField(func: KProperty<*>) {
        val field = func.javaField!!
        val putType = if (Modifier.isStatic(field.modifiers)) GETSTATIC
        else GETFIELD
        if (putType == GETSTATIC) visitVarInsn(ALOAD, 0)
        visitFieldInsn(
            GETFIELD,
            Type.getInternalName(field.declaringClass),
            field.name,
            Type.getInternalName(field.type)
        )
    }

    /**
     * Doesnt work on local variables
     */
    fun <T> setField(func: KProperty<T>, value: T) {
        val field = func.javaField!!

        val putType = if (Modifier.isStatic(field.modifiers)) PUTSTATIC
        else PUTFIELD
        if (putType == PUTFIELD) visitVarInsn(ALOAD, 0)
        visitLdcInsn(value)
        visitFieldInsn(
            PUTFIELD,
            Type.getInternalName(field.declaringClass),
            field.name,
            Type.getInternalName(field.type)
        )
    }
    fun newNullLocal(name: String, initType: KClass<*>): Int {
        val type = initType.asmType()
        val index: Int = sorter.newLocal(type)
        adapter.aconst(null)
        adapter.store(index, type)
        return index
    }
    fun newLocal(name: String, initVal: Any): Int {
        val type = initVal::class.asmType()
        val index: Int = sorter.newLocal(type)
        adapter.aconst(initVal)
        adapter.store(index, type)
        return index
    }
    fun localName(i: Int) = locals.getOrNull(i)
    fun const(number: Any) {
        adapter.aconst(number)
    }

    fun returnVoid() {
        visitInsn(RETURN)
    }
    fun returnLast() {
        adapter.areturn(returnType.asmType())
    }

    infix fun Int.addParams(paramIndex: Int) {
        val type = paramTypes[paramIndex].asmType()
        adapter.load(this + 1, type)
        adapter.load(paramIndex + 1, paramTypes[paramIndex].asmType())
        adapter.add(type)
    }
    infix fun Int.subParams(paramIndex: Int) {
        val type = paramTypes[paramIndex].asmType()
        adapter.load(this + 1, type)
        adapter.load(paramIndex + 1, paramTypes[paramIndex].asmType())
        adapter.sub(type)
    }
    infix fun Int.mulParams(paramIndex: Int) {
        val type = paramTypes[paramIndex].asmType()
        adapter.load(this + 1, type)
        adapter.load(paramIndex + 1, paramTypes[paramIndex].asmType())
        adapter.mul(type)
    }
    infix fun Int.divParams(paramIndex: Int) {
        val type = paramTypes[paramIndex].asmType()
        adapter.load(this + 1, type)
        adapter.load(paramIndex + 1, paramTypes[paramIndex].asmType())
        adapter.div(type)
    }
    infix fun Int.modParams(paramIndex: Int) {
        val type = paramTypes[paramIndex].asmType()
        adapter.load(this + 1, type)
        adapter.load(paramIndex + 1, paramTypes[paramIndex].asmType())
        adapter.rem(type)
    }

    infix fun Number.add(number: Number) {
        adapter.aconst(this)
        adapter.aconst(number)
        adapter.add(number::class.asmType())
    }
    infix fun Number.sub(number: Number) {
        adapter.aconst(this)
        adapter.aconst(number)
        adapter.sub(number::class.asmType())
    }
    infix fun Number.mul(number: Number) {
        adapter.aconst(this)
        adapter.aconst(number)
        adapter.mul(number::class.asmType())
    }
    infix fun Number.div(number: Number) {
        adapter.aconst(this)
        adapter.aconst(number)
        adapter.div(number::class.asmType())
    }
    infix fun Number.mod(number: Number) {
        adapter.aconst(this)
        adapter.aconst(number)
        adapter.rem(number::class.asmType())
    }

    fun setLocal(i: Int, v: Any) {
        adapter.load(i, v::class.asmType())
        adapter.aconst(v)
    }
    fun setLocalNull(i: Int, v: KClass<*>) {
        adapter.load(i, v.asmType())
        adapter.aconst(null)
    }

    fun call(params: List<Any>, func: KFunction<*>) {
        val method = func.javaMethod!!
        val mods = method.modifiers
        val isStatic = Modifier.isStatic(mods)
        val isAbstract = Modifier.isAbstract(mods)
        val isInterface = Modifier.isInterface(mods)
        val owner = Type.getInternalName(method.declaringClass)
        val desc = Type.getMethodDescriptor(method)
        val name = method.name
        params.forEach {
            if (it is Param) visitVarInsn(ALOAD, it.index) else visitLdcInsn(it)
        }
        if (name.contains($$"$lambda")) adapter.invokedynamic(name, desc, method.handle(), params.toTypedArray())
        else if (isInterface) adapter.invokeinterface(owner, name, desc)
        else if (isAbstract) adapter.invokevirtual(owner, name, desc, false)
        else if (isStatic) adapter.invokestatic(owner, name, desc, false)
        else adapter.invokedynamic(name, desc, method.handle(), params.toTypedArray())
    }


    fun Method.handle(): Handle {
        val ownerClass= declaringClass
        val owner = Type.getInternalName(ownerClass)
        val name = name
        val descriptor = Type.getMethodDescriptor(this)
        val isInterface = ownerClass.isInterface
        var tag: Int
        val modifiers = modifiers
        tag = if (Modifier.isStatic(modifiers)) H_INVOKESTATIC
        else if (Modifier.isPrivate(modifiers)) H_INVOKESPECIAL
        else if (isInterface) H_INVOKEINTERFACE
        else H_INVOKEVIRTUAL
        return Handle(tag, owner, name, descriptor, isInterface)
    }
    companion object {
        fun KClass<*>.internalName(): String = when(this) {
            Boolean::class -> "Z"
            Byte::class -> "B"
            Short::class -> "S"
            Int::class -> "I"
            Long::class -> "J"
            Float::class -> "F"
            Double::class -> "D"
            Char::class -> "C"
            Void::class, Unit::class -> "V"
            BooleanArray::class -> "[Z"
            ByteArray::class -> "[B"
            ShortArray::class -> "[S"
            IntArray::class -> "[I"
            LongArray::class -> "[J"
            FloatArray::class -> "[F"
            DoubleArray::class -> "[D"
            CharArray::class -> "[C"
            Array::class -> throw IllegalArgumentException("Non primitive array types are not yet supported");
            else -> "L${Type.getInternalName(java)};"
        }
        fun Number.asmOffset() = when(this) {
            is Int, is Short, is Byte -> 0
            is Long -> 1
            is Float -> 2
            else -> 3
        }

        fun KClass<*>.asmType(): Type = when(this) {
            Boolean::class -> Type.BOOLEAN_TYPE
            Byte::class -> Type.BYTE_TYPE
            Short::class -> Type.SHORT_TYPE
            Int::class -> Type.INT_TYPE
            Long::class -> Type.LONG_TYPE
            Float::class -> Type.FLOAT_TYPE
            Double::class -> Type.DOUBLE_TYPE
            Char::class -> Type.CHAR_TYPE
            Void::class, Unit::class -> Type.VOID_TYPE
            else -> Type.getType(java)
        }
    }
}