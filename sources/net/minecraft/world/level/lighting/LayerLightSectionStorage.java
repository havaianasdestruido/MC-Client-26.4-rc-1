package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.DataLayerStorageMap;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/LayerLightSectionStorage.class */
public abstract class LayerLightSectionStorage<M extends DataLayerStorageMap<M>> {
    private final LightLayer layer;
    protected final LightChunkGetter chunkSource;
    protected volatile M visibleSectionData;
    protected final M updatingSectionData;
    protected volatile boolean hasInconsistencies;
    protected final Long2ByteMap sectionStates = new Long2ByteOpenHashMap();
    private final LongSet columnsWithSources = new LongOpenHashSet();
    protected final LongSet changedSections = new LongOpenHashSet();
    protected final LongSet sectionsAffectedByLightUpdates = new LongOpenHashSet();
    protected final Long2ObjectMap<DataLayer> queuedSections = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap());
    private final LongSet columnsToRetainQueuedDataFor = new LongOpenHashSet();
    private final LongSet toRemove = new LongOpenHashSet();

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract int getLightValue(final long blockNode);

    /* JADX INFO: Access modifiers changed from: protected */
    public LayerLightSectionStorage(final LightLayer layer, final LightChunkGetter chunkSource, final M initialMap) {
        this.layer = layer;
        this.chunkSource = chunkSource;
        this.updatingSectionData = initialMap;
        this.visibleSectionData = (M) initialMap.copy();
        this.visibleSectionData.disableCache();
        this.sectionStates.defaultReturnValue((byte) 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean storingLightForSection(final long sectionNode) {
        return getDataLayer(sectionNode, true) != null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataLayer getDataLayer(final long sectionNode, final boolean updating) {
        return getDataLayer((LayerLightSectionStorage<M>) (updating ? this.updatingSectionData : this.visibleSectionData), sectionNode);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataLayer getDataLayer(final M sections, final long sectionNode) {
        return sections.getLayer(sectionNode);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataLayer getDataLayerToWrite(final long sectionNode) {
        DataLayer dataLayer = this.updatingSectionData.getLayer(sectionNode);
        if (dataLayer == null) {
            return null;
        }
        if (this.changedSections.add(sectionNode)) {
            dataLayer = dataLayer.copy();
            this.updatingSectionData.setLayer(sectionNode, dataLayer);
            this.updatingSectionData.clearCache();
        }
        return dataLayer;
    }

    public DataLayer getDataLayerData(final long sectionNode) {
        DataLayer layer = (DataLayer) this.queuedSections.get(sectionNode);
        if (layer != null) {
            return layer;
        }
        return getDataLayer(sectionNode, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getStoredLevel(final long blockNode) {
        long sectionNode = SectionPos.blockToSection(blockNode);
        DataLayer layer = getDataLayer(sectionNode, true);
        return layer.get(SectionPos.sectionRelative(BlockPos.getX(blockNode)), SectionPos.sectionRelative(BlockPos.getY(blockNode)), SectionPos.sectionRelative(BlockPos.getZ(blockNode)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setStoredLevel(final long blockNode, final int level) {
        DataLayer layer;
        long sectionNode = SectionPos.blockToSection(blockNode);
        if (this.changedSections.add(sectionNode)) {
            layer = this.updatingSectionData.copyDataLayer(sectionNode);
        } else {
            layer = getDataLayer(sectionNode, true);
        }
        layer.set(SectionPos.sectionRelative(BlockPos.getX(blockNode)), SectionPos.sectionRelative(BlockPos.getY(blockNode)), SectionPos.sectionRelative(BlockPos.getZ(blockNode)), level);
        LongSet longSet = this.sectionsAffectedByLightUpdates;
        Objects.requireNonNull(longSet);
        SectionPos.aroundAndAtBlockPos(blockNode, this::add);
    }

    protected void markSectionAndNeighborsAsAffected(final long sectionNode) {
        int x = SectionPos.x(sectionNode);
        int y = SectionPos.y(sectionNode);
        int z = SectionPos.z(sectionNode);
        for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                for (int offsetY = -1; offsetY <= 1; offsetY++) {
                    this.sectionsAffectedByLightUpdates.add(SectionPos.asLong(x + offsetX, y + offsetY, z + offsetZ));
                }
            }
        }
    }

    protected DataLayer createDataLayer(final long sectionNode) {
        DataLayer queuedLayer = (DataLayer) this.queuedSections.get(sectionNode);
        if (queuedLayer != null) {
            return queuedLayer;
        }
        return new DataLayer();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean hasInconsistencies() {
        return this.hasInconsistencies;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void markNewInconsistencies(final LightEngine<M, ?> engine) {
        if (!this.hasInconsistencies) {
            return;
        }
        this.hasInconsistencies = false;
        LongIterator it = this.toRemove.iterator();
        while (it.hasNext()) {
            long node = ((Long) it.next()).longValue();
            DataLayer queued = (DataLayer) this.queuedSections.remove(node);
            DataLayer stored = this.updatingSectionData.removeLayer(node);
            if (this.columnsToRetainQueuedDataFor.contains(SectionPos.getZeroNode(node))) {
                if (queued != null) {
                    this.queuedSections.put(node, queued);
                } else if (stored != null) {
                    this.queuedSections.put(node, stored);
                }
            }
        }
        this.updatingSectionData.clearCache();
        LongIterator it2 = this.toRemove.iterator();
        while (it2.hasNext()) {
            long node2 = ((Long) it2.next()).longValue();
            onNodeRemoved(node2);
            this.changedSections.add(node2);
        }
        this.toRemove.clear();
        ObjectIterator<Long2ObjectMap.Entry<DataLayer>> iterator = Long2ObjectMaps.fastIterator(this.queuedSections);
        while (iterator.hasNext()) {
            Long2ObjectMap.Entry<DataLayer> entry = (Long2ObjectMap.Entry) iterator.next();
            long sectionNode = entry.getLongKey();
            if (storingLightForSection(sectionNode)) {
                DataLayer data = (DataLayer) entry.getValue();
                if (this.updatingSectionData.getLayer(sectionNode) != data) {
                    this.updatingSectionData.setLayer(sectionNode, data);
                    this.changedSections.add(sectionNode);
                }
                iterator.remove();
            }
        }
        this.updatingSectionData.clearCache();
    }

    protected void onNodeAdded(final long sectionNode) {
    }

    protected void onNodeRemoved(final long sectionNode) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setLightEnabled(final long zeroNode, final boolean enable) {
        if (enable) {
            this.columnsWithSources.add(zeroNode);
        } else {
            this.columnsWithSources.remove(zeroNode);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean lightOnInSection(final long sectionNode) {
        long zeroNode = SectionPos.getZeroNode(sectionNode);
        return this.columnsWithSources.contains(zeroNode);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean lightOnInColumn(final long sectionZeroNode) {
        return this.columnsWithSources.contains(sectionZeroNode);
    }

    public void retainData(final long zeroNode, final boolean retain) {
        if (retain) {
            this.columnsToRetainQueuedDataFor.add(zeroNode);
        } else {
            this.columnsToRetainQueuedDataFor.remove(zeroNode);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void queueSectionData(final long sectionNode, final DataLayer data) {
        if (data != null) {
            this.queuedSections.put(sectionNode, data);
            this.hasInconsistencies = true;
            return;
        }
        this.queuedSections.remove(sectionNode);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateSectionStatus(final long sectionNode, final boolean sectionEmpty) {
        byte state = this.sectionStates.get(sectionNode);
        byte newState = SectionState.hasData(state, !sectionEmpty);
        if (state == newState) {
            return;
        }
        putSectionState(sectionNode, newState);
        int neighborIncrement = sectionEmpty ? -1 : 1;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    if (offsetX != 0 || offsetY != 0 || offsetZ != 0) {
                        long neighborNode = SectionPos.offset(sectionNode, offsetX, offsetY, offsetZ);
                        byte neighborState = this.sectionStates.get(neighborNode);
                        putSectionState(neighborNode, SectionState.neighborCount(neighborState, SectionState.neighborCount(neighborState) + neighborIncrement));
                    }
                }
            }
        }
    }

    protected void putSectionState(final long sectionNode, final byte state) {
        if (state != 0) {
            if (this.sectionStates.put(sectionNode, state) == 0) {
                initializeSection(sectionNode);
            }
        } else if (this.sectionStates.remove(sectionNode) != 0) {
            removeSection(sectionNode);
        }
    }

    private void initializeSection(final long sectionNode) {
        if (!this.toRemove.remove(sectionNode)) {
            this.updatingSectionData.setLayer(sectionNode, createDataLayer(sectionNode));
            this.changedSections.add(sectionNode);
            onNodeAdded(sectionNode);
            markSectionAndNeighborsAsAffected(sectionNode);
            this.hasInconsistencies = true;
        }
    }

    private void removeSection(final long sectionNode) {
        this.toRemove.add(sectionNode);
        this.hasInconsistencies = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void swapSectionMap() {
        if (!this.changedSections.isEmpty()) {
            M copy = (M) this.updatingSectionData.copy();
            copy.disableCache();
            this.visibleSectionData = copy;
            this.changedSections.clear();
        }
        if (!this.sectionsAffectedByLightUpdates.isEmpty()) {
            LongIterator iterator = this.sectionsAffectedByLightUpdates.iterator();
            while (iterator.hasNext()) {
                long sectionNode = iterator.nextLong();
                this.chunkSource.onLightUpdate(this.layer, SectionPos.of(sectionNode));
            }
            this.sectionsAffectedByLightUpdates.clear();
        }
    }

    public SectionType getDebugSectionType(final long sectionNode) {
        return SectionState.type(this.sectionStates.get(sectionNode));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/lighting/LayerLightSectionStorage$SectionState.class */
    public static class SectionState {
        public static final byte EMPTY = 0;
        private static final int MIN_NEIGHBORS = 0;
        private static final int MAX_NEIGHBORS = 26;
        private static final byte HAS_DATA_BIT = 32;
        private static final byte NEIGHBOR_COUNT_BITS = 31;

        protected SectionState() {
        }

        public static byte hasData(final byte state, final boolean hasData) {
            return (byte) (hasData ? state | 32 : state & (-33));
        }

        public static byte neighborCount(final byte state, final int neighborCount) {
            if (neighborCount < 0 || neighborCount > 26) {
                throw new IllegalArgumentException("Neighbor count was not within range [0; 26]");
            }
            return (byte) ((state & (-32)) | (neighborCount & 31));
        }

        public static boolean hasData(final byte state) {
            return (state & 32) != 0;
        }

        public static int neighborCount(final byte state) {
            return state & 31;
        }

        public static SectionType type(final byte state) {
            if (state == 0) {
                return SectionType.EMPTY;
            }
            if (hasData(state)) {
                return SectionType.LIGHT_AND_DATA;
            }
            return SectionType.LIGHT_ONLY;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/lighting/LayerLightSectionStorage$SectionType.class */
    public enum SectionType {
        EMPTY("2"),
        LIGHT_ONLY("1"),
        LIGHT_AND_DATA("0");
        
        private final String display;

        SectionType(final String display) {
            this.display = display;
        }

        public String display() {
            return this.display;
        }
    }
}
