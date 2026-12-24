package net.thebrokenscript.brokencore.impl.client.commands

import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.coordinates.RotationArgument
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import net.thebrokenscript.brokencore.api.client.dsl.clientCoordinates
import net.thebrokenscript.brokencore.api.client.dsl.clientSourceStack
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.chat
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.dsl.miximpl.overrides
import net.thebrokenscript.brokencore.api.dsl.miximpl.updateOverrides
import net.thebrokenscript.brokencore.impl.client.commands.ClientInspectCommands.addClientInspectCommands

object BCClientCommands {
    fun <S : SharedSuggestionProvider> register(dispatcher: CommandDispatcher<S>) {
        CommandDSL(dispatcher) {
            group("bcc") {
                addClientInspectCommands()

                group("camera") {
                    add("on") {
                        MC.gameRenderer.mainCamera.overrides.active = true
                        MC.chat("Turned camera override on!".green)
                        0
                    }

                    add("off") {
                        MC.gameRenderer.mainCamera.overrides.active = false
                        MC.chat("Turned camera override off!".green)
                        0
                    }

                    add("toggle") {
                        val ov = MC.gameRenderer.mainCamera.overrides

                        ov.active = !ov.active

                        val status = if (ov.active) "on" else "off"

                        MC.chat("Toggled camera override to $status!".green)
                        0
                    }

                    add("position [pos]", Vec3Argument.vec3()) {
                        val pos = it.clientCoordinates("pos").getPosition(it.clientSourceStack())

                        MC.gameRenderer.mainCamera.overrides.transform.position = pos.toVector3f()
                        MC.gameRenderer.mainCamera.updateOverrides()
                        MC.chat("Set camera position to $pos!".green)
                        0
                    }

                    add("rotation [rot]", RotationArgument.rotation()) {
                        val rot = it.clientCoordinates("rot").getRotation(it.clientSourceStack())

                        MC.gameRenderer.mainCamera.overrides.transform.rotation.pitch = rot.x
                        MC.gameRenderer.mainCamera.overrides.transform.rotation.yaw = rot.y
                        MC.gameRenderer.mainCamera.updateOverrides()
                        MC.chat("Set camera rotation to ${rot.x}, ${rot.y}!".green)
                        0
                    }
                }
            }
        }
    }
}