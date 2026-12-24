package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess;
import net.thebrokenscript.brokencore.impl.debug.info.DebugBlockValue;
import net.thebrokenscript.brokencore.impl.debug.info.DebugChunkValue;
import net.thebrokenscript.brokencore.impl.debug.info.DebugEntityValue;
import net.thebrokenscript.brokencore.impl.debug.subscribers.ClientDebugSubscriber;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubEvent;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ClientPacketListenerDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.GuiDebugExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin extends ClientCommonPacketListenerImpl implements ClientPacketListenerDebugExt {
    @Shadow private ClientLevel level;
    @Unique private ClientDebugSubscriber bc$debugSubscriber;

    protected ClientPacketListenerMixin(
        Minecraft minecraft,
        Connection connection,
        CommonListenerCookie commonListenerCookie
    ) {
        super(minecraft, connection, commonListenerCookie);
    }

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$setupDebugSub(
        Minecraft minecraft,
        Connection connection,
        CommonListenerCookie commonListenerCookie,
        CallbackInfo ci
    ) {
        this.bc$debugSubscriber = new ClientDebugSubscriber((ClientPacketListener) (Object) this);
    }

    @Inject(
        method = "handleLogin",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/debug/DebugRenderer;clear()V"
        )
    )
    public void bc$handleLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
        this.bc$debugSubscriber.clear();
    }

    @Inject(
        method = "handleRemoveEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V"
        )
    )
    public void bc$debugRemoveEntity(ClientboundRemoveEntitiesPacket packet, CallbackInfo ci) {
        packet.getEntityIds().forEach((entityId) -> {
            if (this.level == null) return;

            var ent = this.level.getEntity(entityId);

            if (ent == null) return;

            this.bc$debugSubscriber.dropEntity(ent);
        });
    }

    @Inject(
        method = "handleForgetLevelChunk",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientChunkCache;drop(Lnet/minecraft/world/level/ChunkPos;)V"
        )
    )
    public void bc$debugForgetChunk(ClientboundForgetLevelChunkPacket packet, CallbackInfo ci) {
        this.bc$debugSubscriber.dropChunk(packet.pos());
    }

    @Inject(
        method = "handleRespawn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/gui/screens/ReceivingLevelScreen$Reason;)V"
        )
    )
    public void bc$debugDropLevel(ClientboundRespawnPacket packet, CallbackInfo ci) {
        this.bc$debugSubscriber.dropLevel();
    }

    @Override
    public void bc$handleDebugChunkValue(final DebugChunkValue data) {
        this.bc$debugSubscriber.updateChunk(this.level.getGameTime(), data.chunkPos(), data.update());
    }

    @Override
    public void bc$handleDebugBlockValue(final DebugBlockValue data) {
        this.bc$debugSubscriber.updateBlock(this.level.getGameTime(), data.blockPos(), data.update());
    }

    @Override
    public void bc$handleDebugEntityValue(final DebugEntityValue data) {
        Entity entity = this.level.getEntity(data.entityId());

        if (entity != null) {
            this.bc$debugSubscriber.updateEntity(this.level.getGameTime(), entity, data.update());
        }
    }

    @Override
    public void bc$handleDebugEvent(final DebugSubEvent<?> event) {
        this.bc$debugSubscriber.pushEvent(this.level.getGameTime(), event);
    }

    @Inject(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/telemetry/WorldSessionTelemetryManager;tick()V"
        )
    )
    public void bc$tickDebugSubscriber(CallbackInfo ci) {
        if (this.level != null) {
            this.bc$debugSubscriber.tick(this.level.getGameTime());
        }
    }

    @Override
    public DebugValueAccess bc$createDebugValueAccess() {
        return this.bc$debugSubscriber.createDebugValueAccess(this.level);
    }

    @Inject(
        method = "handleDebugSample",
        at = @At("TAIL")
    )
    public void bc$handleDebugSample(ClientboundDebugSamplePacket packet, CallbackInfo ci) {
        ((GuiDebugExt) minecraft.gui).bc$debugScreenOverlay()
            .logRemoteSample(packet.sample(), packet.debugSampleType());
    }
}
