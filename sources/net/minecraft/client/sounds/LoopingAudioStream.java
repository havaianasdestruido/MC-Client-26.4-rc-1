package net.minecraft.client.sounds;

import java.io.BufferedInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;

/* loaded from: client (1).jar:net/minecraft/client/sounds/LoopingAudioStream.class */
public class LoopingAudioStream implements AudioStream {
    private final AudioStreamProvider provider;
    private AudioStream stream;
    private final BufferedInputStream bufferedInputStream;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/sounds/LoopingAudioStream$AudioStreamProvider.class */
    public interface AudioStreamProvider {
        AudioStream create(final InputStream inputStream) throws IOException;
    }

    /* loaded from: client (1).jar:net/minecraft/client/sounds/LoopingAudioStream$NoCloseBuffer.class */
    private static class NoCloseBuffer extends FilterInputStream {
        private NoCloseBuffer(final InputStream in) {
            super(in);
        }

        @Override // java.io.FilterInputStream, java.io.InputStream, java.io.Closeable, java.lang.AutoCloseable
        public void close() {
        }
    }

    public LoopingAudioStream(final AudioStreamProvider provider, final InputStream originalInputStream) throws IOException {
        this.provider = provider;
        this.bufferedInputStream = new BufferedInputStream(originalInputStream);
        this.bufferedInputStream.mark(Integer.MAX_VALUE);
        this.stream = provider.create(new NoCloseBuffer(this.bufferedInputStream));
    }

    @Override // net.minecraft.client.sounds.AudioStream
    public AudioFormat getFormat() {
        return this.stream.getFormat();
    }

    @Override // net.minecraft.client.sounds.AudioStream
    public ByteBuffer read(final int expectedSize) throws IOException {
        ByteBuffer result = this.stream.read(expectedSize);
        if (!result.hasRemaining()) {
            this.stream.close();
            this.bufferedInputStream.reset();
            this.stream = this.provider.create(new NoCloseBuffer(this.bufferedInputStream));
            result = this.stream.read(expectedSize);
        }
        return result;
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        this.stream.close();
        this.bufferedInputStream.close();
    }
}
