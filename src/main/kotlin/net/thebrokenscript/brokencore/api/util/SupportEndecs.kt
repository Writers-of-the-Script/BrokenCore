package net.thebrokenscript.brokencore.api.util

import com.mojang.authlib.GameProfile
import io.wispforest.endec.Endec
import io.wispforest.endec.StructEndec
import io.wispforest.endec.impl.BuiltInEndecs
import io.wispforest.endec.impl.StructEndecBuilder

object SupportEndecs {
    val GAME_PROFILE: StructEndec<GameProfile> = StructEndecBuilder.of(
        BuiltInEndecs.UUID.fieldOf("id", GameProfile::getId),
        Endec.STRING.fieldOf("name", GameProfile::getName),
        ::GameProfile
    )
}