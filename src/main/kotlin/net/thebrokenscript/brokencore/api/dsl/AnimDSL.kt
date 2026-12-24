@file:JvmName("AnimUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.client.animation.AnimationDefinition

val AnimationDefinition.timeLength get() = lengthInSeconds.toLong() * 1000L * 1.2
