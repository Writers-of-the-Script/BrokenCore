package net.thebrokenscript.brokencore.api.commands

import com.mojang.brigadier.builder.ArgumentBuilder

typealias CommandArg<S> = ArgumentBuilder<S, out ArgumentBuilder<S, *>>
