package net.minecraft.server.level;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;

/* loaded from: client (1).jar:net/minecraft/server/level/SimulationChunkTracker.class */
public class SimulationChunkTracker extends ChunkTracker {
    public static final int MAX_LEVEL = 33;
    protected final Long2ByteMap chunks;
    private final TicketStorage ticketStorage;

    public SimulationChunkTracker(final TicketStorage ticketStorage) {
        super(34, 16, 256);
        this.chunks = new Long2ByteOpenHashMap();
        this.ticketStorage = ticketStorage;
        ticketStorage.setSimulationChunkUpdatedListener(this::update);
        this.chunks.defaultReturnValue((byte) 33);
    }

    @Override // net.minecraft.server.level.ChunkTracker
    protected int getLevelFromSource(final long to) {
        return this.ticketStorage.getTicketLevelAt(to, true);
    }

    public int getLevel(final ChunkPos node) {
        return getLevel(node.pack());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    public int getLevel(final long node) {
        return this.chunks.get(node);
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected void setLevel(final long node, final int level) {
        if (level >= 33) {
            this.chunks.remove(node);
        } else {
            this.chunks.put(node, (byte) level);
        }
    }

    public void runAllUpdates() {
        runUpdates(Integer.MAX_VALUE);
    }
}
