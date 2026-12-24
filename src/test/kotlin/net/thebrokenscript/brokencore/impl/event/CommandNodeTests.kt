package net.thebrokenscript.brokencore.impl.event

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.tree.ArgumentCommandNode
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.thebrokenscript.brokencore.api.commands.CommandNode
import kotlin.test.Test
import kotlin.test.assertEquals

class CommandNodeTests {
    @Test
    fun testParsing() {
        val node = CommandNode.create(CommandDispatcher<CommandSourceStack>())

        node.add(
            "foo bar baz [foo] [bar] [baz]",
            StringArgumentType.string(),
            IntegerArgumentType.integer(),
            FloatArgumentType.floatArg()
        ) { 0 }

        val expected = Commands.literal("foo").then(
            Commands.literal("bar").then(
                Commands.literal("baz").then(
                    Commands.argument(
                        "foo", StringArgumentType.string()
                    ).then(
                        Commands.argument(
                            "bar", IntegerArgumentType.integer()
                        ).then(Commands.argument("baz", FloatArgumentType.floatArg()))
                    )
                )
            )
        ).build()

        val output = node.roots[0].build()

        val exp = getParts(expected).joinToString(" ")
        val out = getParts(output).joinToString(" ")

        assertEquals(exp, out, "Expected output did not match the generated command!")
    }

    private fun <S> getParts(node: com.mojang.brigadier.tree.CommandNode<S>): List<String> {
        val parts = mutableListOf(if (node is ArgumentCommandNode<S, *>) "[${node.name}]" else node.name)

        for (part in node.children) {
            parts += getParts(part)
        }

        return parts
    }
}
