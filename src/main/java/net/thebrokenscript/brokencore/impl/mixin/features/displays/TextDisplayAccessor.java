package net.thebrokenscript.brokencore.impl.mixin.features.displays;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.TextDisplay.class)
public interface TextDisplayAccessor {
    @Invoker("getText")
    Component bc$getText();

    @Invoker("setText")
    void bc$setText(Component text);
}
