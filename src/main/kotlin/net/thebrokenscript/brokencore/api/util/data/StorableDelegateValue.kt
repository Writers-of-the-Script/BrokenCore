package net.thebrokenscript.brokencore.api.util.data
import kotlin.reflect.KMutableProperty0
import kotlin.reflect.KProperty

@Suppress("classname") private object real
@Suppress("classname") object unbind
@Suppress("UNCHECKED_CAST")
fun <T> real(prop: KMutableProperty0<Any>): T {
    prop.set(real)
    val v = prop.get()
    prop.set(real)
    return v as T
}
// Somehow works without true reflection (it doesn't require the reflection api)
class StorableDelegateValue<T>(private var stored: T) {
    var getterFunc: (() -> T)? = null
    var isReal = false
    operator fun getValue(v: T, prop: KProperty<*>): T = if (isReal) stored else getterFunc?.invoke() ?: stored
    @Suppress("UNCHECKED_CAST") operator fun setValue(owner: T, prop: KProperty<*>, v: Any){
        if (v == real) isReal = !isReal
        else if (v === unbind) getterFunc = null
        else if (v is Function0<*>) getterFunc = v as? (() -> T) ?: throw IllegalArgumentException("Invalid lambda return type")
        else if (v as? T != null) stored = v
        else throw IllegalArgumentException("Incorrect value type")
    }
}