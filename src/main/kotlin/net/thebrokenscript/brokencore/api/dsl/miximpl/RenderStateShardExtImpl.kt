package net.thebrokenscript.brokencore.api.dsl.miximpl

import net.minecraft.client.renderer.RenderStateShard
import net.thebrokenscript.brokencore.impl.mixin.client.features.render.RenderStateShardAccessor

val RenderStateShard.name: String get() = (this as RenderStateShardAccessor).`bc$getName`()
