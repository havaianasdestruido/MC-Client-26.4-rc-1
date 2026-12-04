package net.minecraft.client.sounds;

import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;

/* loaded from: client (1).jar:net/minecraft/client/sounds/AudioStream.class */
public interface AudioStream extends Closeable {
    AudioFormat getFormat();

    ByteBuffer read(final int expectedSize) throws IOException;
}
