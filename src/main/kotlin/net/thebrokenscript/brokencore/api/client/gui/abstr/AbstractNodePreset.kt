package net.thebrokenscript.brokencore.api.client.gui.abstr

import kotlinx.serialization.json.JsonObject

abstract class AbstractNodePreset<T: AbstractGuiNode> {
    abstract fun load(node: T, jsonObject: JsonObject)
    abstract fun save(node: T): JsonObject
}