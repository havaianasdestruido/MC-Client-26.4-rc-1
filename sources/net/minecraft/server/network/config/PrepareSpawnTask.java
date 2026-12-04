package net.minecraft.server.network.config;

import com.mojang.logging.LogUtils;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkLoadCounter;
import net.minecraft.server.level.PlayerSpawnFinder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/network/config/PrepareSpawnTask.class */
public class PrepareSpawnTask implements ConfigurationTask {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ConfigurationTask.Type TYPE = new ConfigurationTask.Type("prepare_spawn");
    public static final int PREPARE_CHUNK_RADIUS = 3;
    private final MinecraftServer server;
    private final NameAndId nameAndId;
    private final LevelLoadListener loadListener;
    private State state;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/network/config/PrepareSpawnTask$State.class */
    public interface State {
    }

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.server.network.config.PrepareSpawnTask.tick():boolean, file: client (1).jar:net/minecraft/server/network/config/PrepareSpawnTask.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    @Override // net.minecraft.server.network.ConfigurationTask
    public boolean tick() {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.server.network.config.PrepareSpawnTask.tick():boolean, file: client (1).jar:net/minecraft/server/network/config/PrepareSpawnTask.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.network.config.PrepareSpawnTask.tick():boolean");
    }

    public PrepareSpawnTask(final MinecraftServer server, final NameAndId nameAndId) {
        this.server = server;
        this.nameAndId = nameAndId;
        this.loadListener = server.getLevelLoadListener();
    }

    @Override // net.minecraft.server.network.ConfigurationTask
    public void start(final Consumer<Packet<?>> connection) {
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(LOGGER);
        try {
            ServerPlayer.SavedPosition loadedPosition = (ServerPlayer.SavedPosition) this.server.getPlayerList().loadPlayerData(this.nameAndId).map(tag -> {
                return TagValueInput.create(reporter, this.server.registryAccess(), tag);
            }).flatMap(tag2 -> {
                return tag2.read(ServerPlayer.SavedPosition.MAP_CODEC);
            }).orElse(ServerPlayer.SavedPosition.EMPTY);
            LevelData.RespawnData respawnData = this.server.getWorldData().overworldData().getRespawnData();
            Optional<ResourceKey<Level>> dimension = loadedPosition.dimension();
            MinecraftServer minecraftServer = this.server;
            Objects.requireNonNull(minecraftServer);
            ServerLevel spawnLevel = (ServerLevel) dimension.map(this::getLevel).orElseGet(() -> {
                ServerLevel spawnDataLevel = this.server.getLevel(respawnData.dimension());
                return spawnDataLevel != null ? spawnDataLevel : this.server.overworld();
            });
            CompletableFuture<Vec3> spawnPosition = (CompletableFuture) loadedPosition.position().map((v0) -> {
                return CompletableFuture.completedFuture(v0);
            }).orElseGet(() -> {
                return PlayerSpawnFinder.findSpawn(spawnLevel, respawnData.pos());
            });
            Vec2 spawnAngle = loadedPosition.rotation().orElse(new Vec2(respawnData.yaw(), respawnData.pitch()));
            this.state = new Preparing(this, spawnLevel, spawnPosition, spawnAngle);
            reporter.close();
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public ServerPlayer spawnPlayer(final Connection connection, final CommonListenerCookie cookie) {
        State state = this.state;
        if (state instanceof Ready) {
            Ready ready = (Ready) state;
            return ready.spawn(connection, cookie);
        }
        throw new IllegalStateException("Player spawn was not ready");
    }

    public void keepAlive() {
        State state = this.state;
        if (state instanceof Ready) {
            Ready ready = (Ready) state;
            ready.keepAlive();
        }
    }

    public void close() {
        State state = this.state;
        if (state instanceof Preparing) {
            Preparing preparing = (Preparing) state;
            preparing.cancel();
        }
        this.state = null;
    }

    @Override // net.minecraft.server.network.ConfigurationTask
    public ConfigurationTask.Type type() {
        return TYPE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/network/config/PrepareSpawnTask$Preparing.class */
    public final class Preparing implements State {
        private final ServerLevel spawnLevel;
        private final CompletableFuture<Vec3> spawnPosition;
        private final Vec2 spawnAngle;
        private CompletableFuture<?> chunkLoadFuture;
        private final ChunkLoadCounter chunkLoadCounter;
        final /* synthetic */ PrepareSpawnTask this$0;

        private Preparing(final PrepareSpawnTask this$0, final ServerLevel spawnLevel, final CompletableFuture<Vec3> spawnPosition, final Vec2 spawnAngle) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.chunkLoadCounter = new ChunkLoadCounter();
            this.spawnLevel = spawnLevel;
            this.spawnPosition = spawnPosition;
            this.spawnAngle = spawnAngle;
        }

        public void cancel() {
            this.spawnPosition.cancel(false);
        }

        public Ready tick() {
            if (!this.spawnPosition.isDone()) {
                return null;
            }
            Vec3 spawnPosition = this.spawnPosition.join();
            if (this.chunkLoadFuture == null) {
                ChunkPos spawnChunk = ChunkPos.containing(BlockPos.containing(spawnPosition));
                this.chunkLoadCounter.track(this.spawnLevel, () -> {
                    this.chunkLoadFuture = this.spawnLevel.getChunkSource().addTicketAndLoadWithRadius(TicketType.PLAYER_SPAWN, spawnChunk, 3);
                });
                this.this$0.loadListener.start(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS, this.chunkLoadCounter.totalChunks());
                this.this$0.loadListener.updateFocus(this.spawnLevel.dimension(), spawnChunk);
            }
            this.this$0.loadListener.update(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS, this.chunkLoadCounter.readyChunks(), this.chunkLoadCounter.totalChunks());
            if (!this.chunkLoadFuture.isDone()) {
                return null;
            }
            this.this$0.loadListener.finish(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS);
            return new Ready(this.this$0, this.spawnLevel, spawnPosition, this.spawnAngle);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/network/config/PrepareSpawnTask$Ready.class */
    public final class Ready implements State {
        private final ServerLevel spawnLevel;
        private final Vec3 spawnPosition;
        private final Vec2 spawnAngle;
        final /* synthetic */ PrepareSpawnTask this$0;

        private Ready(final PrepareSpawnTask this$0, final ServerLevel spawnLevel, final Vec3 spawnPosition, final Vec2 spawnAngle) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.spawnLevel = spawnLevel;
            this.spawnPosition = spawnPosition;
            this.spawnAngle = spawnAngle;
        }

        public void keepAlive() {
            this.spawnLevel.getChunkSource().addTicketWithRadius(TicketType.PLAYER_SPAWN, ChunkPos.containing(BlockPos.containing(this.spawnPosition)), 3);
        }

        public ServerPlayer spawn(final Connection connection, final CommonListenerCookie cookie) {
            ChunkPos spawnChunk = ChunkPos.containing(BlockPos.containing(this.spawnPosition));
            this.spawnLevel.waitForEntities(spawnChunk, 3);
            ServerPlayer player = new ServerPlayer(this.this$0.server, this.spawnLevel, cookie.gameProfile(), cookie.clientInformation());
            ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(player.problemPath(), PrepareSpawnTask.LOGGER);
            try {
                Optional<U> map = this.this$0.server.getPlayerList().loadPlayerData(this.this$0.nameAndId).map(tag -> {
                    return TagValueInput.create(reporter, this.this$0.server.registryAccess(), tag);
                });
                Objects.requireNonNull(player);
                map.ifPresent(this::load);
                player.snapTo(this.spawnPosition, this.spawnAngle.x, this.spawnAngle.y);
                this.this$0.server.getPlayerList().placeNewPlayer(connection, player, cookie);
                map.ifPresent(tag2 -> {
                    player.loadAndSpawnEnderPearls(tag2);
                    player.loadAndSpawnParentVehicle(tag2);
                });
                reporter.close();
                return player;
            } catch (Throwable th) {
                try {
                    reporter.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
    }
}
