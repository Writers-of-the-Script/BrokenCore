package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.DataFixer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.main.GameConfig;
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptionEntryList;
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntryList;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.GuiDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(Minecraft.class)
public class MinecraftMixin implements MinecraftDebugExt {
    @Shadow @Final public File gameDirectory;
    @Shadow @Final private DataFixer fixerUpper;
    @Shadow @Final public Gui gui;
    @Unique private DebugScreenEntryList bc$debugEntries;
    @Unique private DebugOptionEntryList bc$debugOptions;

    @Inject(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setWindowActive(Z)V"
        )
    )
    public void bc$initDebugEntries(GameConfig gameConfig, CallbackInfo ci) {
        bc$debugEntries = new DebugScreenEntryList(gameDirectory, fixerUpper);
        bc$debugOptions = new DebugOptionEntryList(gameDirectory, fixerUpper);
    }

    @Override
    public DebugScreenEntryList bc$debugEntries() {
        return bc$debugEntries;
    }

    @Override
    public DebugOptionEntryList bc$debugOptions() {
        return bc$debugOptions;
    }

    @WrapOperation(
        method = "runTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;logFrameDuration(J)V"
        )
    )
    public void bc$logFrameDuration(DebugScreenOverlay instance, long frameDuration, Operation<Void> original) {
        original.call(instance, frameDuration);
        ((GuiDebugExt) gui).bc$debugScreenOverlay().logFrameDuration(frameDuration);
    }

    @WrapOperation(
        method = "runTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;showDebugScreen()Z"
        )
    )
    public boolean bc$allowOurDebugScreenYouImbecile(DebugScreenOverlay instance, Operation<Boolean> original) {
        return original.call(instance) || ((GuiDebugExt) gui).bc$debugScreenOverlay().showDebugScreen();
    }
}
