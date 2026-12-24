package net.thebrokenscript.brokencore.impl.mixin.client.patches;

import net.minecraft.client.main.Main;
import org.lwjgl.system.Platform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Objects;

@Mixin(Main.class)
public class HeadlessDisableMixin {
    @Redirect(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Ljava/lang/System;setProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
        )
    )
    private static String bc$disableHeadless(String key, String value) {
        if (Platform.get() == Platform.MACOSX) return System.setProperty(key, value);
        if (Objects.equals(key, "java.awt.headless")) return "";

        return System.setProperty(key, value);
    }
}
