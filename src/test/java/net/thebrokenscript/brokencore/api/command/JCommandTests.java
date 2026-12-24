package net.thebrokenscript.brokencore.api.command;

import com.mojang.brigadier.CommandDispatcher;
import net.thebrokenscript.brokencore.api.commands.CommandDSL;
import org.junit.jupiter.api.Test;

public class JCommandTests {
    @Test
    public void testCommands() {
        new CommandDSL<>(new CommandDispatcher<>(), null, b -> {
            b.group("nested", g -> {
                g.add("test", (cx) -> {
                    // whatever

                    return 0;
                });
            });
        });
    }
}
