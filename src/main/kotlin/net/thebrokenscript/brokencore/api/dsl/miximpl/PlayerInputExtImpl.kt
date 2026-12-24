package net.thebrokenscript.brokencore.api.dsl.miximpl

import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.mixinterfaces.PlayerInputExt

val ServerPlayer.strafeInput get() = (this as PlayerInputExt).`bc$getStrafe`()
val ServerPlayer.forwardInput get() = (this as PlayerInputExt).`bc$getForward`()
val ServerPlayer.isJumpInput get() = (this as PlayerInputExt).`bc$getJumping`()
val ServerPlayer.isSneakInput get() = (this as PlayerInputExt).`bc$getSneaking`()
val ServerPlayer.isLeftInput get() = strafeInput > 0
val ServerPlayer.isRightInput get() = strafeInput < 0
val ServerPlayer.isForwardInput get() = forwardInput > 0
val ServerPlayer.isBackwardInput get() = forwardInput < 0
