package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.ClientEvents;
import net.thebrokenscript.brokencore.api.event.game.LevelTickEvents;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow @Nullable public ClientLevel level;

    @Shadow @javax.annotation.Nullable public LocalPlayer player;

    // I hate this thing.
    @Inject(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;tick(Ljava/util/function/BooleanSupplier;)V",
            shift = At.Shift.BY,
            by = -3
        )
    )
    public void bc$tickLevelPre(CallbackInfo ci) {
        if (this.level != null) {
            GameEvent.call(LevelTickEvents.PRE, new LevelTickEvents.Data(this.level));
        }
    }

    @Inject(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;tick(Ljava/util/function/BooleanSupplier;)V",
            shift = At.Shift.AFTER
        )
    )
    public void bc$tickLevelPost(CallbackInfo ci) {
        if (this.level != null) {
            GameEvent.call(LevelTickEvents.POST, new LevelTickEvents.Data(this.level));
        }
    }

    @Unique private boolean bc$canceledScreen = false;

    @Definition(
        id = "screen",
        field = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;"
    )
    @Definition(
        id = "guiScreen",
        local = @Local(
            type = Screen.class,
            argsOnly = true
        )
    )
    @Expression("this.screen = @(guiScreen)")
    @ModifyExpressionValue(
        method = "setScreen",
        at = @At("MIXINEXTRAS:EXPRESSION")
    )
    public Screen bc$setScreenProxy(Screen original) {
        bc$canceledScreen = false;

        var event = new ClientEvents.OpenScreen(original);

        bc$canceledScreen = event.getCanceled();
        original = event.getScreen();

        return original;
    }

    @Definition(
        id = "screen",
        field = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;"
    )
    @Definition(
        id = "guiScreen",
        local = @Local(
            type = Screen.class,
            argsOnly = true
        )
    )
    @Expression("this.screen = guiScreen")
    @Inject(
        method = "setScreen",
        at = @At(
            value = "MIXINEXTRAS:EXPRESSION",
            shift = At.Shift.AFTER
        ),
        cancellable = true
    )
    public void bc$cancelScreen(Screen guiScreen, CallbackInfo ci) {
        if (bc$canceledScreen) ci.cancel();
    }
}
