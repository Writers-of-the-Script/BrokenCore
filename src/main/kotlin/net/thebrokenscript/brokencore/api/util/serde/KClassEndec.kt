package net.thebrokenscript.brokencore.api.util.serde

import io.wispforest.endec.*
import io.wispforest.endec.impl.StructField
import io.wispforest.owo.serialization.endec.MinecraftEndecs
import io.wispforest.owo.serialization.format.nbt.NbtEndec
import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor

inline val <reified S : Any> KClass<S>.endec
    get() = KClassEndec(this)

/**
 * An [Endec] for a Kotlin class with a primary constructor, automatically mapping the constructor parameters to fields
 * (assuming that the parameter names match the field names).
 *
 * @see [Constructors](<https://kotlinlang.org/docs/classes.html#constructors>)
 */
class KClassEndec<S : Any>(private val clazz: KClass<S>) : StructEndec<S> {
    private val constructor = clazz.primaryConstructor ?: error("No primary constructor for $clazz")

    @Suppress("UNCHECKED_CAST")
    private val properties = constructor.parameters.map { p ->
        clazz.memberProperties.singleOrNull { it.name == p.name } as? KProperty1<S, Any>
            ?: error("No property found for constructor parameter '${p.name}' in $clazz")
    }

    /**
     * note: this must be lazy so [class2endec] can be initialized first
     */
    private val fields by lazy { properties.map { it.fieldInfo } }

    @Suppress("UNCHECKED_CAST")
    private val <F : Any> KProperty1<S, F>.fieldInfo: FieldInfo<F>
        get() {
            val clazz = returnType.classifier as? KClass<F> ?: error("Property '${name}' has no classifier in $clazz")
            val endec = class2endec[clazz] as? Endec<F> ?: error("No Endec found for class $clazz")
            val name = name.replace(Regex("([a-z])([A-Z])"), "$1_$2").lowercase()
            val field = endec.fieldOf<S>(name) { this.get(it) }

            return FieldInfo(this.name, name, endec, field)
        }

    override fun encodeStruct(
        ctx: SerializationContext, serializer: Serializer<*>, struct: Serializer.Struct, value: S
    ) {
        for (field in fields) {
            field.field.encodeField(ctx, serializer, struct, value)
        }
    }

    // hopefully i did this correctly - Dominik
    override fun decodeStruct(
        ctx: SerializationContext, deserializer: Deserializer<*>, struct: Deserializer.Struct
    ): S {
        val args = mutableMapOf<KParameter, Any?>()

        for ((fName, name, _, field) in fields) {
            var value: Any? = null
            var found = false
            try {
                deserializer.tryRead {
                    value = field.decodeField(ctx, it, struct)
                    found = true
                }
            } catch (e: StructField.StructFieldException) {
                val param = constructor.parameters.firstOrNull { it.name == fName }
                if (param?.isOptional != true) throw e
            }

            if (found) {
                val param = constructor.parameters.firstOrNull { it.name == fName }
                    ?: error("No constructor parameter found for field '${name}' in $clazz")
                args[param] = value
            }
        }

        return constructor.callBy(args)
    }

    /**
     * Registers an endec for a specific class type.
     * If a field of your struct is of this type,
     * it will be automatically serialized and deserialized using the provided endec.
     */
    inline fun <reified T : Any> withEndec(endec: Endec<T>): KClassEndec<S> {
        return withEndec(T::class, endec)
    }

    fun <T : Any> withEndec(clazz: KClass<T>, endec: Endec<T>): KClassEndec<S> {
        class2endec[clazz] = endec
        return this
    }

    private val class2endec: MutableMap<KClass<*>, Endec<*>> = DEFAULT_ENDECS.toMutableMap()

    companion object {
        val DEFAULT_ENDECS: Map<KClass<*>, Endec<*>> by lazy {
            mapOf(
                e(Endec.VOID),
                e(Endec.BOOLEAN),
                e(Endec.BYTE),
                e(Endec.SHORT),
                e(Endec.INT),
                e(Endec.LONG),
                e(Endec.FLOAT),
                e(Endec.DOUBLE),
                e(Endec.STRING),
                e(Endec.BYTES),
                e(MinecraftEndecs.VECTOR3F),
                e(MinecraftEndecs.BLOCK_POS),
                e(MinecraftEndecs.VEC3D),
                e(MinecraftEndecs.VEC3I),
                e(ExtraEndecs.VECTOR4F),
                e(MinecraftEndecs.BLOCK_HIT_RESULT),
                e(MinecraftEndecs.CHUNK_POS),
                e(MinecraftEndecs.TEXT),
                e(MinecraftEndecs.PACKET_BYTE_BUF),
                e(MinecraftEndecs.ITEM_STACK),
                e(MinecraftEndecs.IDENTIFIER),
                e(NbtEndec.ELEMENT),
                e(NbtEndec.COMPOUND),
                e(ExtraEndecs.BLOCK_POS_LIST), // TODO(rdh): Proper mutable list support
                e(ExtraEndecs.UUID_SET), // TODO(rdh): Proper mutable list support
                e(ExtraEndecs.UUID_ENDEC),
            )
        }

        private inline fun <reified T : Any> e(endec: Endec<T>): Pair<KClass<T>, Endec<T>> {
            return T::class to endec
        }
    }

    override fun equals(other: Any?): Boolean {
        return this === other || (other is KClassEndec<*> && this.clazz == other.clazz)
    }

    override fun hashCode(): Int {
        return clazz.hashCode()
    }

    private inner class FieldInfo<F>(
        val fieldName: String, val serializedName: String, val endec: Endec<F>, val field: StructField<S, F>
    ) {
        operator fun component1() = fieldName
        operator fun component2() = serializedName
        operator fun component3() = endec
        operator fun component4() = field
    }
}