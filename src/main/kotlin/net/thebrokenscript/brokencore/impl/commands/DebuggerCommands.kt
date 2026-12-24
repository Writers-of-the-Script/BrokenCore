package net.thebrokenscript.brokencore.impl.commands

import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.commands.SuggestingArgument
import net.thebrokenscript.brokencore.api.commands.suggestion.StringCollectionSuggestionProvider
import net.thebrokenscript.brokencore.api.debug.Debugger
import net.thebrokenscript.brokencore.api.dsl.*
import net.thebrokenscript.brokencore.api.learner.util.PlayerBase
import net.thebrokenscript.brokencore.impl.registry.BCPackets

object DebuggerCommands {


    fun CommandDSL<CommandSourceStack>.addDebuggerCommands() {

        group("debugger") {
            group("player_base") {
                add("fetch [player]", EntityArgument.players()) { cx ->
                    val player = EntityArgument.getPlayer(cx, "player")
                    PlayerBase.baseObjects[player.uuid]?.let {
                        val tag = CompoundTag()
                        tag.putUUID("u", player.uuid)
                        tag.put("b", it.toNbt())
                        NbtUtils.prettyPrint(tag)
                        player.sendPacket(BCPackets.SEND_PLAYER_BASE.of(tag))
                    }
                    0
                }
                add("clear") {
                    it.source.player?.sendPacket(BCPackets.CLEAR_PLAYER_BASE)
                    0
                }
            }

            add("toggle [category]",
                SuggestingArgument(StringArgumentType.string(), StringCollectionSuggestionProvider(
                Debugger.debuggerCategories))) {
                val category = StringArgumentType.getString(it, "category")

                if (!Debugger.debuggerCategories.contains(category)) {
                    it.fail("Unknown debugger category \"$category\"")
                } else {
                    val debuggers = Debugger.enabledDebuggers
                    if (debuggers.contains(category)) {
                        debuggers.remove(category)
                        it.source.sendSuccess("Debugger Category $category Disabled")
                    } else {
                        debuggers.add(category)
                        it.source.sendSuccess("Debugger Category $category Enabled")
                    }
                }
                0
            }
            add("start") {
                Debugger.enabled = true
                it.source.sendSuccess("Debugging Started")
                0
            }
            add("tickspeed [ticksPerDebugTick]", IntegerArgumentType.integer()) {
                val int = IntegerArgumentType.getInteger(it, "ticksPerDebugTick")
                Debugger.tickspeed = int
                0
            }
            add("test [thing]",
                SuggestingArgument(StringArgumentType.string(), StringCollectionSuggestionProvider(Debugger.tests.keys))) {
                val thing = Debugger.tests[StringArgumentType.getString(it, "thing")]
                Debugger.testLevel = it.source.level.dimension()
                if (thing != null) thing(it)
                0
            }
            add("remove_value [valName] [type]",
                StringArgumentType.string(),
                SuggestingArgument(StringArgumentType.string(), StringCollectionSuggestionProvider(
                    listOf("constant", "incrementor")
                ))) {
                val valName = StringArgumentType.getString(it, "valName")
                when(val type = StringArgumentType.getString(it, "type")) {
                    "incrementor" -> {
                        if (Debugger.getValue(valName) != null) it.warn("Incrementor $valName doesn't exist")
                        else it.success("Removed incrementor $valName")
                        Debugger.removeIncrementor(valName)
                    }
                    "constant" -> {
                        if (Debugger.getValue(valName) != null) it.warn("Value $valName doesn't exist")
                        else it.success("Removed value $valName")
                        Debugger.removeValue(valName)
                    }
                    else -> it.fail("Unknown value type $type")
                }
                0
            }
            add("set_value [valName] [type] [double]",
                StringArgumentType.string(),
                SuggestingArgument(StringArgumentType.string(), StringCollectionSuggestionProvider(
                    listOf("constant", "incrementor")
                )), DoubleArgumentType.doubleArg()) {
                val valName = StringArgumentType.getString(it, "valName")
                val value = DoubleArgumentType.getDouble(it, "double")
                when(val type = StringArgumentType.getString(it, "type")) {
                    "incrementor" -> {
                        if (Debugger.getValue(valName) != null) it.warn("Replaced existing value $valName")
                        else it.success("Added incrementor $valName")

                        Debugger.addIncrementor(valName, value)
                    }
                    "constant" -> {
                        if (Debugger.getValue(valName) != null) it.warn("Replaced existing value $valName")
                        else it.success("Added constant $valName")
                        Debugger.addValue(valName, value)
                    }
                    else -> it.fail("Unknown value type $type")
                }
                0
            }
            add("query_value [type] [valName]",
                SuggestingArgument(StringArgumentType.string(), StringCollectionSuggestionProvider(
                    listOf("constant", "incrementor")
                )),
                SuggestingArgument(StringArgumentType.string(), StringCollectionSuggestionProvider(Debugger.valueNames)),
            ) {
                val valName = StringArgumentType.getString(it, "valName")
                val type = StringArgumentType.getString(it, "type")
                val v = when(type) {
                    "incrementor" -> run {
                        val v = Debugger.getIncrementor(valName)
                        if (v.first == null || v.second == null) {
                            it.fail("Unknown value $valName")
                            return@add 0
                        }
                        v
                    }
                    "constant" -> Debugger.getValue(valName) ?: run {
                        it.fail("Unknown value $valName")
                        return@add 0
                    }
                    else -> {
                        it.fail("Unknown value type $type")
                        return@add 0
                    }
                }
                when(type) {
                    "incrementor" -> run {
                        @Suppress("UNCHECKED_CAST")
                        v as Pair<Double, Double>
                        it.success("increment: ${v.first}, value:${v.second}")
                    }
                    "constant" -> run {
                        @Suppress("UNCHECKED_CAST")
                        v as Double
                        it.success("$v")
                    }
                }
                0
            }


            add("stop") {
                Debugger.enabled = false
                it.source.sendSuccess("Debugging Stopped")
                Debugger.debuggables.clear()
                Debugger.ticks = 0
                0
            }
            add("tick [times]", IntegerArgumentType.integer()) {
                val int = IntegerArgumentType.getInteger(it, "times")
                Debugger.ticks = int
                0
            }
        }
    }


}