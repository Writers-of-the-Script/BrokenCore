package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.Target;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import java.util.Set;

@Mixin(Path.class)
public interface PathAccessor {
    @Accessor("reached")
    boolean bc$reached();

    @Accessor("nodes")
    List<Node> bc$nodes();

    @Accessor("debugData")
    Path.DebugData bc$debugData();

    @Accessor("debugData")
    void bc$setDebugData(Path.DebugData data);

    @Invoker("setDebug")
    void bc$setDebug(Node[] openSet, Node[] closedSet, Set<Target> targetNodes);
}
