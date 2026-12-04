package net.minecraft.client.sounds;

import com.mojang.renderpearl.backend.opengl.GlConst;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import java.io.IOException;
import java.nio.ByteBuffer;

/* loaded from: client (1).jar:net/minecraft/client/sounds/FloatSampleSource.class */
public interface FloatSampleSource extends FiniteAudioStream {
    public static final int EXPECTED_MAX_FRAME_SIZE = 8192;

    boolean readChunk(FloatConsumer output) throws IOException;

    @Override // net.minecraft.client.sounds.AudioStream
    default ByteBuffer read(final int expectedSize) throws IOException {
        ChunkedSampleByteBuf output = new ChunkedSampleByteBuf(expectedSize + 8192);
        while (readChunk(output) && output.size() < expectedSize) {
        }
        return output.get();
    }

    @Override // net.minecraft.client.sounds.FiniteAudioStream
    default ByteBuffer readAll() throws IOException {
        ChunkedSampleByteBuf output = new ChunkedSampleByteBuf(GlConst.GL_COLOR_BUFFER_BIT);
        do {
        } while (readChunk(output));
        return output.get();
    }
}
