package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.DataLayerStorageMap;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/DataLayerStorageMap.class */
public abstract class DataLayerStorageMap<M extends DataLayerStorageMap<M>> {
    private static final int CACHE_SIZE = 2;
    private final long[] lastSectionKeys = new long[2];
    private final DataLayer[] lastSections = new DataLayer[2];
    private boolean cacheEnabled;
    protected final Long2ObjectOpenHashMap<DataLayer> map;

    public abstract M copy();

    /* JADX INFO: Access modifiers changed from: protected */
    public DataLayerStorageMap(final Long2ObjectOpenHashMap<DataLayer> map) {
        this.map = map;
        clearCache();
        this.cacheEnabled = true;
    }

    public DataLayer copyDataLayer(final long sectionNode) {
        DataLayer newDataLayer = ((DataLayer) this.map.get(sectionNode)).copy();
        this.map.put(sectionNode, newDataLayer);
        clearCache();
        return newDataLayer;
    }

    public boolean hasLayer(final long sectionNode) {
        return this.map.containsKey(sectionNode);
    }

    public DataLayer getLayer(final long sectionNode) {
        if (this.cacheEnabled) {
            for (int i = 0; i < 2; i++) {
                if (sectionNode == this.lastSectionKeys[i]) {
                    return this.lastSections[i];
                }
            }
        }
        DataLayer data = (DataLayer) this.map.get(sectionNode);
        if (data != null) {
            if (this.cacheEnabled) {
                for (int i2 = 1; i2 > 0; i2--) {
                    this.lastSectionKeys[i2] = this.lastSectionKeys[i2 - 1];
                    this.lastSections[i2] = this.lastSections[i2 - 1];
                }
                this.lastSectionKeys[0] = sectionNode;
                this.lastSections[0] = data;
            }
            return data;
        }
        return null;
    }

    public DataLayer removeLayer(final long sectionNode) {
        return (DataLayer) this.map.remove(sectionNode);
    }

    public void setLayer(final long sectionNode, final DataLayer layer) {
        this.map.put(sectionNode, layer);
    }

    public void clearCache() {
        for (int i = 0; i < 2; i++) {
            this.lastSectionKeys[i] = Long.MAX_VALUE;
            this.lastSections[i] = null;
        }
    }

    public void disableCache() {
        this.cacheEnabled = false;
    }
}
