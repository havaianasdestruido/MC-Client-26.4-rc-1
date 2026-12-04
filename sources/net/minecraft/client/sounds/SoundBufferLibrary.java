package net.minecraft.client.sounds;

import com.mojang.blaze3d.audio.SoundBuffer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/sounds/SoundBufferLibrary.class */
public class SoundBufferLibrary {
    private final ResourceProvider resourceManager;
    private final Map<Identifier, CompletableFuture<SoundBuffer>> cache = new HashMap();

    public SoundBufferLibrary(final ResourceProvider resourceProvider) {
        this.resourceManager = resourceProvider;
    }

    public CompletableFuture<SoundBuffer> getCompleteBuffer(final Identifier location) {
        return this.cache.computeIfAbsent(location, l -> {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    InputStream is = this.resourceManager.open(l);
                    FiniteAudioStream as = new JOrbisAudioStream(is);
                    try {
                        ByteBuffer data = as.readAll();
                        SoundBuffer soundBuffer = new SoundBuffer(data, as.getFormat());
                        as.close();
                        if (is != null) {
                            is.close();
                        }
                        return soundBuffer;
                    } catch (Throwable t$) {
                        try {
                            as.close();
                        } catch (Throwable x2) {
                            t$.addSuppressed(x2);
                        }
                        throw t$;
                    }
                } catch (IOException e) {
                    throw new CompletionException(e);
                }
            }, Util.nonCriticalIoPool());
        });
    }

    public CompletableFuture<AudioStream> getStream(final Identifier location, final boolean looping) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                InputStream is = this.resourceManager.open(location);
                return looping ? new LoopingAudioStream(JOrbisAudioStream::new, is) : new JOrbisAudioStream(is);
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        }, Util.nonCriticalIoPool());
    }

    public void clear() {
        this.cache.values().forEach(future -> {
            future.thenAccept((v0) -> {
                v0.discardAlBuffer();
            });
        });
        this.cache.clear();
    }

    public CompletableFuture<?> preload(final Collection<Sound> sounds) {
        return CompletableFuture.allOf((CompletableFuture[]) sounds.stream().map(sound -> {
            return getCompleteBuffer(sound.getPath());
        }).toArray(x$0 -> {
            return new CompletableFuture[x$0];
        }));
    }

    public void enumerate(final DebugOutput debugOutput) {
        this.cache.forEach(id, bufferFuture -> {
            SoundBuffer buffer = (SoundBuffer) bufferFuture.getNow(null);
            if (buffer != null && buffer.isValid()) {
                debugOutput.accountBuffer(id, buffer.size(), buffer.format());
            }
        });
    }

    /* loaded from: client (1).jar:net/minecraft/client/sounds/SoundBufferLibrary$DebugOutput.class */
    public interface DebugOutput {
        void accountBuffer(Identifier id, int size, AudioFormat format);

        /* loaded from: client (1).jar:net/minecraft/client/sounds/SoundBufferLibrary$DebugOutput$Counter.class */
        public static class Counter implements DebugOutput {
            private int totalCount;
            private long totalSize;

            @Override // net.minecraft.client.sounds.SoundBufferLibrary.DebugOutput
            public void accountBuffer(final Identifier id, final int size, final AudioFormat format) {
                this.totalCount++;
                this.totalSize += size;
            }

            public int totalCount() {
                return this.totalCount;
            }

            public long totalSize() {
                return this.totalSize;
            }
        }
    }
}
