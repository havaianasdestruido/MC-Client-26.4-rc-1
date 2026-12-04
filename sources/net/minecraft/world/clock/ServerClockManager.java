package net.minecraft.world.clock;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.timeline.Timeline;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/world/clock/ServerClockManager.class */
public class ServerClockManager extends SavedData implements ClockManager {
    public static final SavedDataType<ServerClockManager> TYPE = new SavedDataType<>(Identifier.withDefaultNamespace("world_clocks"), () -> {
        return new ServerClockManager(PackedClockStates.EMPTY);
    }, PackedClockStates.CODEC.xmap(ServerClockManager::new, (v0) -> {
        return v0.packState();
    }), DataFixTypes.SAVED_DATA_WORLD_CLOCKS);
    private final PackedClockStates packedClockStates;
    private MinecraftServer server;
    private final Map<Holder<WorldClock>, ServerClockInstance> clocks = new HashMap();

    /* loaded from: client (1).jar:net/minecraft/world/clock/ServerClockManager$MoveResult.class */
    public enum MoveResult {
        NO_TIME_MARKER_FOUND,
        NOT_MOVED,
        MOVED
    }

    @Override // net.minecraft.world.clock.ClockManager
    public /* bridge */ /* synthetic */ ClockInstance getInstance(final Holder definition) {
        return getInstance((Holder<WorldClock>) definition);
    }

    private ServerClockManager(final PackedClockStates packedClockStates) {
        this.packedClockStates = packedClockStates;
    }

    public void init(final MinecraftServer server) {
        this.server = server;
        server.registryAccess().lookupOrThrow((ResourceKey) Registries.WORLD_CLOCK).listElements().forEach(definition -> {
            this.clocks.put(definition, new ServerClockInstance());
        });
        server.registryAccess().lookupOrThrow((ResourceKey) Registries.TIMELINE).listElements().forEach(timeline -> {
            ((Timeline) timeline.value()).registerTimeMarkers(this::registerTimeMarker);
        });
        this.packedClockStates.clocks().forEach(definition2, state -> {
            ServerClockInstance instance = getInstance((Holder<WorldClock>) definition2);
            instance.loadFrom(state);
        });
    }

    private void registerTimeMarker(final ResourceKey<ClockTimeMarker> timeMarkerId, final ClockTimeMarker timeMarker) {
        getInstance(timeMarker.clock()).timeMarkers.put(timeMarkerId, timeMarker);
    }

    public PackedClockStates packState() {
        return new PackedClockStates(Util.mapValues(this.clocks, (v0) -> {
            return v0.packState();
        }));
    }

    public void tick() {
        boolean advanceTime = ((Boolean) this.server.getGlobalGameRules().get(GameRules.ADVANCE_TIME)).booleanValue();
        if (advanceTime) {
            this.clocks.values().forEach((v0) -> {
                v0.tick();
            });
            setDirty();
        }
    }

    @Override // net.minecraft.world.clock.ClockManager
    public ServerClockInstance getInstance(final Holder<WorldClock> definition) {
        ServerClockInstance instance = this.clocks.get(definition);
        if (instance == null) {
            throw new IllegalStateException("No clock initialized for definition: " + String.valueOf(definition));
        }
        return instance;
    }

    public void setTotalTicks(final Holder<WorldClock> clock, final long totalTicks) {
        modifyClock(clock, instance -> {
            instance.totalTicks = totalTicks;
            instance.partialTick = 0.0f;
        });
    }

    public MoveResult moveToTimeMarker(final Holder<WorldClock> clock, final ResourceKey<ClockTimeMarker> timeMarkerId) {
        MutableObject<MoveResult> result = new MutableObject<>();
        modifyClock(clock, instance -> {
            ClockTimeMarker timeMarker = instance.timeMarkers.get(timeMarkerId);
            if (timeMarker == null) {
                result.setValue(MoveResult.NO_TIME_MARKER_FOUND);
            } else if (timeMarker.occursAt(instance.totalTicks)) {
                result.setValue(MoveResult.NOT_MOVED);
            } else {
                instance.totalTicks = timeMarker.resolveTimeToMoveTo(instance.totalTicks);
                instance.partialTick = 0.0f;
                result.setValue(MoveResult.MOVED);
            }
        });
        return (MoveResult) result.get();
    }

    public void addTicks(final Holder<WorldClock> clock, final int ticks) {
        modifyClock(clock, instance -> {
            instance.totalTicks = Math.max(instance.totalTicks + ticks, 0L);
        });
    }

    public void setPaused(final Holder<WorldClock> clock, final boolean paused) {
        modifyClock(clock, instance -> {
            instance.paused = paused;
        });
    }

    public void setRate(final Holder<WorldClock> clock, final float rate) {
        modifyClock(clock, instance -> {
            instance.rate = rate;
        });
    }

    private void modifyClock(final Holder<WorldClock> clock, final Consumer<? super ServerClockInstance> action) {
        ServerClockInstance instance = getInstance(clock);
        action.accept(instance);
        Map<Holder<WorldClock>, ClockNetworkState> updates = Map.of(clock, instance.packNetworkState(this.server));
        this.server.getPlayerList().broadcastAll(new ClientboundSetTimePacket(getGameTime(), updates));
        setDirty();
        for (ServerLevel level : this.server.getAllLevels()) {
            level.environmentAttributes().invalidateTickCache();
        }
    }

    public ClientboundSetTimePacket createFullSyncPacket() {
        return new ClientboundSetTimePacket(getGameTime(), Util.mapValues(this.clocks, clock -> {
            return clock.packNetworkState(this.server);
        }));
    }

    private long getGameTime() {
        return this.server.overworld().getGameTime();
    }

    public boolean isAtTimeMarker(final Holder<WorldClock> clock, final ResourceKey<ClockTimeMarker> timeMarkerId) {
        ServerClockInstance clockInstance = getInstance(clock);
        ClockTimeMarker timeMarker = clockInstance.timeMarkers.get(timeMarkerId);
        return timeMarker != null && timeMarker.occursAt(clockInstance.totalTicks);
    }

    public Stream<ResourceKey<ClockTimeMarker>> commandTimeMarkersForClock(final Holder<WorldClock> clock) {
        return getInstance(clock).timeMarkers.entrySet().stream().filter(entry -> {
            return ((ClockTimeMarker) entry.getValue()).showInCommands();
        }).map((v0) -> {
            return v0.getKey();
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/clock/ServerClockManager$ServerClockInstance.class */
    public static class ServerClockInstance implements ClockInstance {
        private long totalTicks;
        private float partialTick;
        private boolean paused;
        private final Map<ResourceKey<ClockTimeMarker>, ClockTimeMarker> timeMarkers = new Reference2ObjectOpenHashMap();
        private float rate = 1.0f;

        public void loadFrom(final ClockState state) {
            this.totalTicks = state.totalTicks();
            this.partialTick = state.partialTick();
            this.rate = state.rate();
            this.paused = state.paused();
        }

        public void tick() {
            if (!this.paused) {
                this.partialTick += this.rate;
                int fullTicks = Mth.floor(this.partialTick);
                this.partialTick -= fullTicks;
                this.totalTicks += fullTicks;
            }
        }

        @Override // net.minecraft.world.clock.ClockInstance
        public long totalTicks() {
            return this.totalTicks;
        }

        @Override // net.minecraft.world.clock.ClockInstance
        public float partialTick() {
            return this.partialTick;
        }

        @Override // net.minecraft.world.clock.ClockInstance
        public float rate() {
            return this.rate;
        }

        @Override // net.minecraft.world.clock.ClockInstance
        public boolean isPaused() {
            return this.paused;
        }

        public ClockState packState() {
            return new ClockState(this.totalTicks, this.partialTick, this.rate, this.paused);
        }

        public ClockNetworkState packNetworkState(final MinecraftServer server) {
            boolean advanceTime = ((Boolean) server.getGlobalGameRules().get(GameRules.ADVANCE_TIME)).booleanValue();
            boolean paused = this.paused || !advanceTime;
            return new ClockNetworkState(this.totalTicks, this.partialTick, paused ? 0.0f : this.rate);
        }
    }
}
