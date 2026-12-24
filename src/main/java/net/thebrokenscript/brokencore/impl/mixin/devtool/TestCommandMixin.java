package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.TestCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.thebrokenscript.brokencore.api.network.PacketSender;
import net.thebrokenscript.brokencore.impl.debug.info.GameTestHighlightPos;
import net.thebrokenscript.brokencore.impl.debug.packets.DebugPackets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TestCommand.class)
public class TestCommandMixin {
    @WrapOperation(
        method = "showPos",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/DebugPackets;sendGameTestAddMarker(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Ljava/lang/String;II)V"
        )
    )
    private static void bc$sendGameTestHighlightPos(
        ServerLevel level,
        BlockPos pos,
        String text,
        int color,
        int lifetimeMillis,
        Operation<Void> original,
        @Local StructureBlockEntity structureBlockEntity,
        @Local(argsOnly = true) CommandSourceStack source
    ) throws CommandSyntaxException {
        var targetPosRelative = pos.subtract(structureBlockEntity.getStructurePos());

        PacketSender.INSTANCE.sendToPlayer(
            source.getPlayerOrException(),
            DebugPackets.S2C_GAME_TEST_HIGHLIGHT_POS.of(new GameTestHighlightPos(pos, targetPosRelative))
        );
    }
}
