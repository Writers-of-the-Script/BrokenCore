package net.thebrokenscript.brokencore.impl.commands

import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import net.minecraft.world.entity.player.Player
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.dsl.format
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.dsl.success
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt
import net.thebrokenscript.brokencore.impl.registry.BCLang

fun CommandDSL<CommandSourceStack>.addCoreEntityCommands() {
    group("entity") {
        add("discard [targets]", EntityArgument.entities()) {
            val targets = EntityArgument.getEntities(it, "targets")

            for (target in targets) {
                if (target !is Player) {
                    target.discard()
                }
            }

            (BCLang.COMMAND_DISCARD_ENTITY_SUCCESS format targets.size)?.success(it)

            0
        }

        add("gravity [targets] [vec]", EntityArgument.entities(), Vec3Argument.vec3(false)) {
            val targets = EntityArgument.getEntities(it, "targets")
            val vec = Vec3Argument.getVec3(it, "vec").toVector3f()

            for (target in targets) {
                if (target is EntityGravityExt) {
                    target.`bc$setCustomGravityDir`(vec)
                }
            }

            "Set gravity for ${targets.size} entities!".c.green.success(it)

            0
        }
    }
}
