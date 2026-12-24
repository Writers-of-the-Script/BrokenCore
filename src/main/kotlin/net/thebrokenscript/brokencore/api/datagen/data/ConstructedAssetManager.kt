package net.thebrokenscript.brokencore.api.datagen.data

import com.google.gson.JsonElement
import net.minecraft.data.PackOutput

open class ConstructedAssetManager {
    protected val constructors = mutableListOf<(PackOutput) -> Unit>()
    protected val built = mutableMapOf<String, JsonElement>()

    open val files get() = built.toMap()

    open fun constructAll(output: PackOutput) = constructors.forEach { it(output) }
    open fun accept(vararg pairs: Pair<String, JsonElement>) = apply { built += pairs }
    open fun register(ctor: (PackOutput) -> Unit) = apply { constructors += ctor }

    operator fun plusAssign(pairs: Array<Pair<String, JsonElement>>) {
        built += pairs
    }

    operator fun plusAssign(pairs: Map<String, JsonElement>) {
        built += pairs
    }
}
