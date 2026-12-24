package net.thebrokenscript.brokencore.neoforge.mixin;

import net.thebrokenscript.brokencore.api.entity.fake_player.FakePlayerPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ICommonPacketListener.class)
public interface ICommonPacketListenerMixin extends PacketListener {
    @Shadow
    Connection getConnection();

    /**
     * @author RedstoneWizard08
     * @reason Fake player listener :P
     */
    @Overwrite
    @SuppressWarnings({"ConstantValue", "UnstableApiUsage"})
    default boolean hasChannel(ResourceLocation payloadId) {
        if (((Object) this) instanceof FakePlayerPacketListener) {
            return false;
        } else {
            return NetworkRegistry.hasChannel(this.getConnection(), this.protocol(), payloadId);
        }
    }
}
