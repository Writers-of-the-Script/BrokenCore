package net.thebrokenscript.brokencore.impl.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.coordinates.BlockPosArgument
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.commands.arguments.ResourceLocationSetArgument
import net.thebrokenscript.brokencore.api.dsl.animate
import net.thebrokenscript.brokencore.api.dsl.fail
import net.thebrokenscript.brokencore.api.dsl.success
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.objects.PlayerAnimationLayers
import net.thebrokenscript.brokencore.impl.commands.ChunkCommands.addChunkCommands
import net.thebrokenscript.brokencore.impl.commands.DebuggerCommands.addDebuggerCommands
import net.thebrokenscript.brokencore.impl.commands.EventCommands.addEventCommands
import net.thebrokenscript.brokencore.impl.commands.InspectCommands.addInspectCommands
import net.thebrokenscript.brokencore.impl.commands.OverlayCommands.addOverlayCommands
import net.thebrokenscript.brokencore.impl.commands.PopupCommands.addPopupCommands
import net.thebrokenscript.brokencore.impl.commands.TimeCommands.addTimeCommands
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import net.thebrokenscript.brokencore.impl.registry.BCChatResponseActions
import net.thebrokenscript.brokencore.impl.registry.BCChatResponseConditions
import net.thebrokenscript.brokencore.impl.resources.ReloadListener

object BCCommands {
    fun register(dispatcher: CommandDispatcher<CommandSourceStack>) {
        CommandDSL(dispatcher) {
            group("bc") {
                beforeAll {
                    if (!devCheck(it)) 0 else null
                }

                addChunkCommands()
                addTimeCommands()
                addOverlayCommands()
                addEventCommands()
                addPopupCommands()
                addInspectCommands()
                addCoreEntityCommands()
                addDebuggerCommands()

                group("response_docs") {
                    add("action [id]", ResourceLocationSetArgument.idSet {
                        BCChatResponseActions.locations
                    }) {
                        val id = it.getArgument("id", ResourceLocation::class.java)
                        val action = BCRegistries.CHAT_RESPONSE_ACTION[id]
                        action?.let { action ->
                            if (action.doc.isNotEmpty())
                                it.success(action.doc)
                            else it.fail("No docs exist for this action.")
                        } ?: it.fail("No action exists at '$id'")
                        0
                    }
                    add("condition [id]", ResourceLocationSetArgument.idSet {
                        BCChatResponseConditions.locations
                    }) {
                        val id = it.getArgument("id", ResourceLocation::class.java)
                        val condition = BCRegistries.CHAT_RESPONSE_CONDITION[id]
                        condition?.let { condition ->
                            if (condition.doc.isNotEmpty())
                                it.success(condition.doc)
                            else it.fail("No docs exist for this condition.")
                        } ?: it.fail("No condition exists at '$id'")
                        0
                    }
                }

                group("xcsf") {
                    add(
                        "place [id] [pos]",
                        ResourceLocationSetArgument.idSet { ReloadListener.xcsfStructures.keys },
                        BlockPosArgument.blockPos()
                    ) {
                        val id = it.getArgument("id", ResourceLocation::class.java)
                        val pos = BlockPosArgument.getBlockPos(it, "pos")
                        val res = ReloadListener.xcsfStructures[id]

                        if (res == null) {
                            it.fail("Failed to find XCSF structure \"$id\"")
                        } else {
                            res.place(it.source.level, pos)
                            it.success("Successfully placed XCSF structure \"$id\" at [${pos.x} ${pos.y} ${pos.z}]!")
                        }

                        0
                    }
                }


                add(
                    "player_anim [player] [layer] [animation] [loop] [syncCamera] [bodyVisible]",
                    EntityArgument.player(),
                    ResourceLocationSetArgument.idSet { PlayerAnimationLayers.ids },
                    StringArgumentType.word(),
                    BoolArgumentType.bool(),
                    BoolArgumentType.bool(),
                    BoolArgumentType.bool()
                ) {
                    val player = EntityArgument.getPlayer(it, "player")
                    val layer = it.getArgument("layer", ResourceLocation::class.java)
                    val animation = StringArgumentType.getString(it, "animation")
                    val loop = BoolArgumentType.getBool(it, "loop")
                    val syncCamera = BoolArgumentType.getBool(it, "syncCamera")
                    val bodyVisible = BoolArgumentType.getBool(it, "bodyVisible")

                    player.animate(layer, animation, loop, syncCamera, bodyVisible)

                    "Playing '$animation' on layer $layer.".success(it)
                    0
                }
            }
        }
    }

    private fun devCheck(it: CommandContext<CommandSourceStack>): Boolean {
        if (!BCConfigs.server.enableCheats) {
            it.fail("Cheats are not enabled!")
            return false
        }

        return true
    }
}