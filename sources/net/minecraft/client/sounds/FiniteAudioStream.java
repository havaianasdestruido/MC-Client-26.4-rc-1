package net.minecraft.client.sounds;

import java.io.IOException;
import java.nio.ByteBuffer;

/* loaded from: client (1).jar:net/minecraft/client/sounds/FiniteAudioStream.class */
public interface FiniteAudioStream extends AudioStream {
    ByteBuffer readAll() throws IOException;
}
