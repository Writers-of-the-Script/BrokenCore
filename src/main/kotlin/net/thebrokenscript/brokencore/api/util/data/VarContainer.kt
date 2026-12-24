package net.thebrokenscript.brokencore.api.util.data

class VarContainer<T>(var v: T) {
    operator fun plusAssign(v: T) {this.v = v}
}
fun <T> hold(v: T) = VarContainer(v)
fun <T> holder() = VarContainer<T?>(null)
