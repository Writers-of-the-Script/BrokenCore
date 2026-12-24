package net.thebrokenscript.brokencore.api.util

import net.thebrokenscript.brokencore.api.dsl.MC
import org.joml.Vector2d


val cursorPos: Vector2d get() = Vector2d(MC.mouseHandler.xpos(), MC.mouseHandler.ypos())
