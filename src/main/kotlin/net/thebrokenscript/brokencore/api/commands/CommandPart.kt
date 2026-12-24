package net.thebrokenscript.brokencore.api.commands

import com.mojang.brigadier.arguments.ArgumentType

class CommandPart(val type: PartType, val name: String, var argument: ArgumentType<*>? = null) {
    override fun toString(): String = "[type = $type; name = $name; argument = $argument]"
}
