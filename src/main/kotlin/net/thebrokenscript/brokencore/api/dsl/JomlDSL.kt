@file:JvmName("JomlUtil")
@file:Suppress("NOTHING_TO_INLINE", "UnusedReceiverParameter")

package net.thebrokenscript.brokencore.api.dsl

import kotlinx.serialization.json.*
import net.minecraft.core.Direction.Axis
import org.joml.*
import kotlin.math.absoluteValue
import kotlin.reflect.KMutableProperty0
import kotlin.reflect.KProperty

//region Json Serialization
fun Vector4i.loadJson(json: JsonArray): Vector4i {
    x = json[0].jsonPrimitive.int
    y = json[1].jsonPrimitive.int
    z = json[2].jsonPrimitive.int
    w = json[3].jsonPrimitive.int
    return this
}

fun Vector4f.loadJson(json: JsonArray): Vector4f {
    x = json[0].jsonPrimitive.float
    y = json[1].jsonPrimitive.float
    z = json[2].jsonPrimitive.float
    w = json[3].jsonPrimitive.float
    return this
}

fun Vector4d.loadJson(json: JsonArray): Vector4d {
    x = json[0].jsonPrimitive.double
    y = json[1].jsonPrimitive.double
    z = json[2].jsonPrimitive.double
    w = json[3].jsonPrimitive.double
    return this
}

fun Vector3i.loadJson(json: JsonArray): Vector3i {
    x = json[0].jsonPrimitive.int
    y = json[1].jsonPrimitive.int
    z = json[2].jsonPrimitive.int
    return this
}

fun Vector3f.loadJson(json: JsonArray): Vector3f {
    x = json[0].jsonPrimitive.float
    y = json[1].jsonPrimitive.float
    z = json[2].jsonPrimitive.float
    return this
}

fun Vector3d.loadJson(json: JsonArray): Vector3d {
    x = json[0].jsonPrimitive.double
    y = json[1].jsonPrimitive.double
    z = json[2].jsonPrimitive.double
    return this
}

fun Vector2i.loadJson(json: JsonArray): Vector2i {
    x = json[0].jsonPrimitive.int
    y = json[1].jsonPrimitive.int
    return this
}

fun Vector2f.loadJson(json: JsonArray): Vector2f {
    x = json[0].jsonPrimitive.float
    y = json[1].jsonPrimitive.float
    return this
}

fun Vector2d.loadJson(json: JsonArray): Vector2d {
    x = json[0].jsonPrimitive.double
    y = json[1].jsonPrimitive.double
    return this
}

fun Vector4ic.toJson() = buildJsonArray {
    add(x())
    add(y())
    add(z())
    add(w())
}

fun Vector4fc.toJson() = buildJsonArray {
    add(x())
    add(y())
    add(z())
    add(w())
}

fun Vector4dc.toJson() = buildJsonArray {
    add(x())
    add(y())
    add(z())
    add(w())
}

fun Vector3ic.toJson() = buildJsonArray {
    add(x())
    add(y())
    add(z())
}

fun Vector3fc.toJson() = buildJsonArray {
    add(x())
    add(y())
    add(z())
}

fun Vector3dc.toJson() = buildJsonArray {
    add(x())
    add(y())
    add(z())
}

fun Vector2ic.toJson() = buildJsonArray {
    add(x())
    add(y())
}

fun Vector2fc.toJson() = buildJsonArray {
    add(x())
    add(y())
}

fun Vector2dc.toJson() = buildJsonArray {
    add(x())
    add(y())
}

//endregion
//region Casting
fun Vector2fc.toDouble() = Vector2d(x().toDouble(), y().toDouble())
fun Vector2fc.toInt() = Vector2i(x().toInt(), y().toInt())
fun Vector3fc.toDouble() = Vector3d(x().toDouble(), y().toDouble(), z().toDouble())
fun Vector3fc.toInt() = Vector3i(x().toInt(), y().toInt(), z().toInt())
fun Vector4fc.toDouble() = Vector4d(x().toDouble(), y().toDouble(), z().toDouble(), w().toDouble())
fun Vector4fc.toInt() = Vector4i(x().toInt(), y().toInt(), z().toInt(), w().toInt())

fun Vector2dc.toFloat() = Vector2f(x().toFloat(), y().toFloat())
fun Vector2dc.toInt() = Vector2i(x().toInt(), y().toInt())
fun Vector3dc.toFloat() = Vector3f(x().toFloat(), y().toFloat(), z().toFloat())
fun Vector3dc.toInt() = Vector3i(x().toInt(), y().toInt(), z().toInt())
fun Vector4dc.toFloat() = Vector4f(x().toFloat(), y().toFloat(), z().toFloat(), w().toFloat())
fun Vector4dc.toInt() = Vector4i(x().toInt(), y().toInt(), z().toInt(), w().toInt())

fun Vector2ic.toFloat() = Vector2f(x().toFloat(), y().toFloat())
fun Vector2ic.toDouble() = Vector2d(x().toDouble(), y().toDouble())
fun Vector3ic.toFloat() = Vector3f(x().toFloat(), y().toFloat(), z().toFloat())
fun Vector3ic.toDouble() = Vector3d(x().toDouble(), y().toDouble(), z().toDouble())
fun Vector4ic.toFloat() = Vector4f(x().toFloat(), y().toFloat(), z().toFloat(), w().toFloat())
fun Vector4ic.toDouble() = Vector4d(x().toDouble(), y().toDouble(), z().toDouble(), w().toDouble())

//endregion
//region Util
val Vector3f.axesByLargest
    get() = Axis.entries.sortedBy {
        this[it.ordinal]
    }
val Vector3f.axesBySmallest
    get() = Axis.entries.sortedBy {
        -this[it.ordinal]
    }

//endregion
//region Delegate properties
val Vector2f.X: KMutableProperty0<Float> inline get() = ::x
val Vector2f.Y: KMutableProperty0<Float> inline get() = ::y
val Vector2i.X: KMutableProperty0<Int> inline get() = ::x
val Vector2i.Y: KMutableProperty0<Int> inline get() = ::y
val Vector2d.X: KMutableProperty0<Double> inline get() = ::x
val Vector2d.Y: KMutableProperty0<Double> inline get() = ::y
val Vector3f.X: KMutableProperty0<Float> inline get() = ::x
val Vector3f.Y: KMutableProperty0<Float> inline get() = ::y
val Vector3f.Z: KMutableProperty0<Float> inline get() = ::z
val Vector3i.X: KMutableProperty0<Int> inline get() = ::x
val Vector3i.Y: KMutableProperty0<Int> inline get() = ::y
val Vector3i.Z: KMutableProperty0<Int> inline get() = ::z
val Vector3d.X: KMutableProperty0<Double> inline get() = ::x
val Vector3d.Y: KMutableProperty0<Double> inline get() = ::y
val Vector3d.Z: KMutableProperty0<Double> inline get() = ::z
val Vector4f.X: KMutableProperty0<Float> inline get() = ::x
val Vector4f.Y: KMutableProperty0<Float> inline get() = ::y
val Vector4f.Z: KMutableProperty0<Float> inline get() = ::z
val Vector4f.W: KMutableProperty0<Float> inline get() = ::z
val Vector4i.X: KMutableProperty0<Int> inline get() = ::x
val Vector4i.Y: KMutableProperty0<Int> inline get() = ::y
val Vector4i.Z: KMutableProperty0<Int> inline get() = ::z
val Vector4i.W: KMutableProperty0<Int> inline get() = ::z
val Vector4d.X: KMutableProperty0<Double> inline get() = ::x
val Vector4d.Y: KMutableProperty0<Double> inline get() = ::y
val Vector4d.Z: KMutableProperty0<Double> inline get() = ::z
val Vector4d.W: KMutableProperty0<Double> inline get() = ::z

//endregion
//region Copy Delegates
operator fun Vector2i.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector2i(x, y)
operator fun Vector2f.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector2f(x, y)
operator fun Vector2d.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector2d(x, y)
operator fun Vector3i.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector3i(x, y, z)
operator fun Vector3f.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector3f(x, y, z)
operator fun Vector3d.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector3d(x, y, z)
operator fun Vector4i.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector4i(x, y, z, w)
operator fun Vector4f.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector4f(x, y, z, w)
operator fun Vector4d.provideDelegate(thisRef: Nothing?, prop: KProperty<*>) = Vector4d(x, y, z, w)
//endregion

// who the fuck decided it would be a good idea to write these all manually
// and **THEN** make the script
// couldn't be me
// - Redstone

val Vector2dc.abs get() = Vector2d(x().absoluteValue, y().absoluteValue)
val Vector3dc.abs get() = Vector3d(x().absoluteValue, y().absoluteValue, z().absoluteValue)
val Vector4dc.abs get() = Vector4d(x().absoluteValue, y().absoluteValue, z().absoluteValue, w().absoluteValue)

val Vector2ic.abs get() = Vector2i(x().absoluteValue, y().absoluteValue)
val Vector3ic.abs get() = Vector3i(x().absoluteValue, y().absoluteValue, z().absoluteValue)
val Vector4ic.abs get() = Vector4i(x().absoluteValue, y().absoluteValue, z().absoluteValue, w().absoluteValue)

val Vector2fc.abs get() = Vector2f(x().absoluteValue, y().absoluteValue)
val Vector3fc.abs get() = Vector3f(x().absoluteValue, y().absoluteValue, z().absoluteValue)
val Vector4fc.abs get() = Vector4f(x().absoluteValue, y().absoluteValue, z().absoluteValue, w().absoluteValue)

operator fun Vector2fc.plus(other: Vector2fc): Vector2f = add(other, Vector2f())

operator fun Vector2dc.plus(other: Vector2dc): Vector2d = add(other, Vector2d())

operator fun Vector2ic.plus(other: Vector2ic): Vector2i = add(other, Vector2i())

operator fun Vector2fc.times(other: Vector2fc): Vector2f = mul(other, Vector2f())
operator fun Vector2fc.times(other: Number): Vector2f = mul(other.toFloat(), Vector2f())

operator fun Vector2dc.times(other: Vector2dc): Vector2d = mul(other, Vector2d())
operator fun Vector2dc.times(other: Number): Vector2d = mul(other.toDouble(), Vector2d())

operator fun Vector2ic.times(other: Vector2ic): Vector2i = mul(other, Vector2i())
operator fun Vector2ic.times(other: Number): Vector2i = mul(other.toInt(), Vector2i())

operator fun Vector2fc.div(other: Vector2fc): Vector2f = div(other, Vector2f())
operator fun Vector2fc.div(other: Number): Vector2f = div(other.toFloat(), Vector2f())

operator fun Vector2dc.div(other: Vector2dc): Vector2d = div(other, Vector2d())
operator fun Vector2dc.div(other: Number): Vector2d = div(other.toDouble(), Vector2d())

operator fun Vector2ic.div(other: Number): Vector2i = div(other.toInt(), Vector2i())

operator fun Vector2fc.minus(other: Vector2fc): Vector2f = sub(other, Vector2f())

operator fun Vector2dc.minus(other: Vector2dc): Vector2d = sub(other, Vector2d())

operator fun Vector2ic.minus(other: Vector2ic): Vector2i = sub(other, Vector2i())

operator fun Vector3fc.plus(other: Vector3fc): Vector3f = add(other, Vector3f())

operator fun Vector3dc.plus(other: Vector3dc): Vector3d = add(other, Vector3d())

operator fun Vector3ic.plus(other: Vector3ic): Vector3i = add(other, Vector3i())

operator fun Vector3fc.times(other: Vector3fc): Vector3f = mul(other, Vector3f())
operator fun Vector3fc.times(other: Number): Vector3f = mul(other.toFloat(), Vector3f())

operator fun Vector3dc.times(other: Vector3dc): Vector3d = mul(other, Vector3d())
operator fun Vector3dc.times(other: Number): Vector3d = mul(other.toDouble(), Vector3d())

operator fun Vector3ic.times(other: Vector3ic): Vector3i = mul(other, Vector3i())
operator fun Vector3ic.times(other: Number): Vector3i = mul(other.toInt(), Vector3i())

operator fun Vector3fc.div(other: Vector3fc): Vector3f = div(other, Vector3f())
operator fun Vector3fc.div(other: Number): Vector3f = div(other.toFloat(), Vector3f())

operator fun Vector3dc.div(other: Vector3dc): Vector3d = div(other, Vector3d())
operator fun Vector3dc.div(other: Number): Vector3d = div(other.toDouble(), Vector3d())

operator fun Vector3ic.div(other: Number): Vector3i = div(other.toInt(), Vector3i())

operator fun Vector3fc.minus(other: Vector3fc): Vector3f = sub(other, Vector3f())

operator fun Vector3dc.minus(other: Vector3dc): Vector3d = sub(other, Vector3d())

operator fun Vector3ic.minus(other: Vector3ic): Vector3i = sub(other, Vector3i())

operator fun Vector4fc.plus(other: Vector4fc): Vector4f = add(other, Vector4f())

operator fun Vector4dc.plus(other: Vector4dc): Vector4d = add(other, Vector4d())

operator fun Vector4ic.plus(other: Vector4ic): Vector4i = add(other, Vector4i())

operator fun Vector4fc.times(other: Vector4fc): Vector4f = mul(other, Vector4f())
operator fun Vector4fc.times(other: Number): Vector4f = mul(other.toFloat(), Vector4f())

operator fun Vector4dc.times(other: Vector4dc): Vector4d = mul(other, Vector4d())
operator fun Vector4dc.times(other: Number): Vector4d = mul(other.toDouble(), Vector4d())

operator fun Vector4ic.times(other: Vector4ic): Vector4i = mul(other, Vector4i())
operator fun Vector4ic.times(other: Number): Vector4i = mul(other.toInt(), Vector4i())

operator fun Vector4fc.div(other: Vector4fc): Vector4f = div(other, Vector4f())
operator fun Vector4fc.div(other: Number): Vector4f = div(other.toFloat(), Vector4f())

operator fun Vector4dc.div(other: Vector4dc): Vector4d = div(other, Vector4d())
operator fun Vector4dc.div(other: Number): Vector4d = div(other.toDouble(), Vector4d())

operator fun Vector4ic.div(other: Vector4ic): Vector4i = div(other, Vector4i())
operator fun Vector4ic.div(other: Number): Vector4i = div(other.toInt(), Vector4i())

operator fun Vector4fc.minus(other: Vector4fc): Vector4f = sub(other, Vector4f())

operator fun Vector4dc.minus(other: Vector4dc): Vector4d = sub(other, Vector4d())

operator fun Vector4ic.minus(other: Vector4ic): Vector4i = sub(other, Vector4i())


