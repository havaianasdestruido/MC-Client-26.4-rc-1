package net.minecraft.client.sounds;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.Library;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.stream.Stream;

/* loaded from: client (1).jar:net/minecraft/client/sounds/ChannelAccess.class */
public class ChannelAccess {
    private final Set<ChannelHandle> channels = Sets.newIdentityHashSet();
    private final Library library;
    private final Executor executor;

    /* loaded from: client (1).jar:net/minecraft/client/sounds/ChannelAccess$ChannelHandle.class */
    public class ChannelHandle {
        private Channel channel;
        private boolean stopped;
        final /* synthetic */ ChannelAccess this$0;

        public boolean isStopped() {
            return this.stopped;
        }

        public ChannelHandle(final ChannelAccess this$0, final Channel channel) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.channel = channel;
        }

        public void execute(final Consumer<Channel> action) {
            this.this$0.executor.execute(() -> {
                if (this.channel != null) {
                    action.accept(this.channel);
                }
            });
        }

        public void release() {
            this.stopped = true;
            this.this$0.library.releaseChannel(this.channel);
            this.channel = null;
        }
    }

    public ChannelAccess(final Library library, final Executor executor) {
        this.library = library;
        this.executor = executor;
    }

    public CompletableFuture<ChannelHandle> createHandle(final Library.Pool pool) {
        CompletableFuture<ChannelHandle> result = new CompletableFuture<>();
        this.executor.execute(() -> {
            Channel channel = this.library.acquireChannel(pool);
            if (channel != null) {
                ChannelHandle handle = new ChannelHandle(this, channel);
                this.channels.add(handle);
                result.complete(handle);
                return;
            }
            result.complete(null);
        });
        return result;
    }

    public void executeOnChannels(final Consumer<Stream<Channel>> action) {
        this.executor.execute(() -> {
            action.accept(this.channels.stream().map(channelHandle -> {
                return channelHandle.channel;
            }).filter((v0) -> {
                return Objects.nonNull(v0);
            }));
        });
    }

    public void scheduleTick() {
        this.executor.execute(() -> {
            Iterator<ChannelHandle> it = this.channels.iterator();
            while (it.hasNext()) {
                ChannelHandle handle = it.next();
                handle.channel.updateStream();
                if (handle.channel.stopped()) {
                    handle.release();
                    it.remove();
                }
            }
        });
    }

    public void clear() {
        this.channels.forEach((v0) -> {
            v0.release();
        });
        this.channels.clear();
    }
}
