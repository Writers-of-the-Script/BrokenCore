package net.thebrokenscript.brokencore.neoforge.mixin.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.FutureChain;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Shadow public ServerPlayer player;

    // fabric's name for this method is different, so we have to do this in loader-specific code
    @WrapOperation(
        method = "lambda$handleChat$6",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/FutureChain;append(Ljava/util/concurrent/CompletableFuture;Ljava/util/function/Consumer;)V"
        )
    )
    public void bc$chatEvent(
        FutureChain instance,
        CompletableFuture<FilteredText> future,
        Consumer<FilteredText> consumer,
        Operation<Void> original,
        @Local PlayerChatMessage chatMsg,
        @Local LocalRef<Component> component
    ) {
        var raw = chatMsg.decoratedContent().getContents() instanceof PlainTextContents contents ? contents.text() : "";
        var event = new PlayerEvents.Chat(player, chatMsg.decoratedContent(), player.getGameProfile().getName(), raw);

        if (GameEvent.callCancelable(PlayerEvents.CHAT, event)) return;

        component.set(event.getModified() ? event.getMessage() : component.get());
        original.call(instance, future, consumer);
    }
}
