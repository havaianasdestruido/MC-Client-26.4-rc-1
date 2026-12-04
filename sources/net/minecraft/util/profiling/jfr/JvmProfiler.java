package net.minecraft.util.profiling.jfr;

import com.mojang.logging.LogUtils;
import java.net.SocketAddress;
import java.nio.file.Path;
import jdk.jfr.FlightRecorder;
import net.minecraft.core.Holder;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/JvmProfiler.class */
public interface JvmProfiler {
    public static final JvmProfiler INSTANCE;

    boolean start(Environment environment);

    Path stop();

    boolean isRunning();

    boolean isAvailable();

    void onServerTick(float averageTickTime);

    void onClientTick(int fps);

    void onPacketReceived(final ConnectionProtocol protocol, final PacketType<?> packetId, final SocketAddress remoteAddress, final int readableBytes);

    void onPacketSent(final ConnectionProtocol protocol, final PacketType<?> packetId, final SocketAddress remoteAddress, final int writtenBytes);

    void onRegionFileRead(RegionStorageInfo info, ChunkPos pos, RegionFileVersion version, int readBytes);

    void onRegionFileWrite(RegionStorageInfo info, ChunkPos pos, RegionFileVersion version, int writtenBytes);

    ProfiledDuration onWorldLoadedStarted();

    ProfiledDuration onChunkGenerate(ChunkPos pos, ResourceKey<Level> dimension, String name);

    ProfiledDuration onStructureGenerate(ChunkPos sourceChunkPos, ResourceKey<Level> dimension, Holder<Structure> structure);

    static {
        INSTANCE = (Runtime.class.getModule().getLayer().findModule("jdk.jfr").isPresent() && FlightRecorder.isAvailable()) ? JfrProfiler.getInstance() : new NoOpProfiler();
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/JvmProfiler$NoOpProfiler.class */
    public static class NoOpProfiler implements JvmProfiler {
        private static final Logger LOGGER = LogUtils.getLogger();
        private static final ProfiledDuration NO_OP_COMMIT = ignored -> {
        };

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public boolean start(final Environment environment) {
            LOGGER.warn("Attempted to start Flight Recorder, but it's not supported on this JVM");
            return false;
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public Path stop() {
            throw new IllegalStateException("Attempted to stop Flight Recorder, but it's not supported on this JVM");
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public boolean isRunning() {
            return false;
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public boolean isAvailable() {
            return false;
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public void onPacketReceived(final ConnectionProtocol protocol, final PacketType<?> packetId, final SocketAddress remoteAddress, final int readableBytes) {
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public void onPacketSent(final ConnectionProtocol protocol, final PacketType<?> packetId, final SocketAddress remoteAddress, final int writtenBytes) {
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public void onRegionFileRead(final RegionStorageInfo info, final ChunkPos pos, final RegionFileVersion version, final int readBytes) {
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public void onRegionFileWrite(final RegionStorageInfo info, final ChunkPos pos, final RegionFileVersion version, final int writtenBytes) {
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public void onServerTick(final float averageTickTime) {
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public void onClientTick(final int fps) {
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public ProfiledDuration onWorldLoadedStarted() {
            return NO_OP_COMMIT;
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public ProfiledDuration onChunkGenerate(final ChunkPos pos, final ResourceKey<Level> dimension, final String name) {
            return null;
        }

        @Override // net.minecraft.util.profiling.jfr.JvmProfiler
        public ProfiledDuration onStructureGenerate(final ChunkPos sourceChunkPos, final ResourceKey<Level> dimension, final Holder<Structure> structure) {
            return NO_OP_COMMIT;
        }
    }
}
