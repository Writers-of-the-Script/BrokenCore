package net.thebrokenscript.brokencore.api.util

class ShouldNeverHappen : RuntimeException {
    constructor() : super("This should never happen.")
    constructor(msg: String) : super("$msg: This should never happen.")
}