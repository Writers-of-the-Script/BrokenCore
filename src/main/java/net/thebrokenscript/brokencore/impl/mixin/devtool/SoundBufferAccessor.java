package net.thebrokenscript.brokencore.impl.mixin.devtool;

import com.mojang.blaze3d.audio.SoundBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.sound.sampled.AudioFormat;
import java.nio.ByteBuffer;

@Mixin(SoundBuffer.class)
public interface SoundBufferAccessor {
    @Accessor("data")
    ByteBuffer bc$data();

    @Accessor("hasAlBuffer")
    boolean bc$hasAlBuffer();

    @Accessor("format")
    AudioFormat bc$format();
}
