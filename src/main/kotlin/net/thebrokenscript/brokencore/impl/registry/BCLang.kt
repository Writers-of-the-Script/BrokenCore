package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCLang {
    val COMMAND_DISCARD_ENTITY_SUCCESS = BCReg.data.lang.set(
        "commands.brokencore.discard_entity.success", "§aSuccessfully discarded §d%1\$s§a entities!"
    )

    val COMMAND_ERROR_NOT_PLAYER =
        BCReg.data.lang.set("commands.brokencore.not_player", "§cThis command must be executed by a player!")

    val BC_CHASE =
        BCReg.data.lang.set("soundCategory.bc_chase", "Chase Themes")
}
