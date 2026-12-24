package net.thebrokenscript.brokencore.impl.mixinterfaces;

import net.minecraft.client.sounds.ChannelAccess;

import java.util.Collection;

public interface ShittyStopChannelsExt extends ShittyStopExt {
    void bc$setBlacklist(Collection<ChannelAccess.ChannelHandle> blacklist);
}
