package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.api.network.BundlePacket
import net.thebrokenscript.brokencore.api.network.PacketInitializer
import net.thebrokenscript.brokencore.api.media.sound.FancyEntitySoundData
import net.thebrokenscript.brokencore.api.media.sound.FancySoundData
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.packets.*

@ForceRuntimeInit
object BCPackets : PacketInitializer() {
    @JvmField
    val OPEN_ALERT_POPUP = register(OpenAlertPopupPacket())

    @JvmField
    val SHOW_OVERLAY = register(ShowOverlayPacket())

    @JvmField
    val CLEAR_OVERLAYS = register(ClearOverlaysPacket())

    @JvmField
    val OVERLAY_QUEUE = register(OverlayQueuePacket())

    @JvmField
    val FORCE_CRASH = register(ForceCrashPacket())

    @JvmField
    val ADD_FAKE_PLAYER = register(AddFakePlayerPacket())

    @JvmField
    val FANCY_SOUND = register(FancySoundData.Packet())

    @JvmField
    val FANCY_ENTITY_SOUND = register(FancyEntitySoundData.Packet())

    @JvmField
    val REMOVE_FAKE_PLAYER = register(RemoveFakePlayerPacket())

    @JvmField
    val FAKE_TIME_OF_DAY = register(FakeTimeOfDayPacket())

    @JvmField
    val CONFIG_UPDATE = register(ConfigUpdatePacket())

    @JvmField
    val CHANGE_DIMENSION_CLIENT_PACKET = register(ClientPlayerDimensionChangePacket())

    @JvmField
    val CLEAR_PLAYER_BASE = register(ClearPlayerBaseDataPacket())

    @JvmField
    val SEND_PLAYER_BASE = register(SendPlayerBaseDataPacket())

    @JvmField
    val CHANGE_BODY_VISIBILITY = register(BodyVisibilityPacket())

    @JvmField
    val BUNDLE_PACKET = register(BundlePacket())

    @JvmField
    internal val CLEAR_SIGHT_PACKET = register(ClearChaseSightTrackerPacket())

    @JvmField
    val ANIMATE_PLAYER = register(AnimatePlayerPacket())

    @JvmField
    val STOP_PLAYER_ANIMATION = register(StopPlayerAnimPacket())
}