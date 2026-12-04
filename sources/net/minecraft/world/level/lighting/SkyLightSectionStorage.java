package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/SkyLightSectionStorage.class */
public class SkyLightSectionStorage extends LayerLightSectionStorage<SkyDataLayerStorageMap> {
    /* JADX INFO: Access modifiers changed from: protected */
    public SkyLightSectionStorage(final LightChunkGetter chunkSource) {
        super(LightLayer.SKY, chunkSource, new SkyDataLayerStorageMap(new Long2ObjectOpenHashMap(), new Long2IntOpenHashMap(), Integer.MAX_VALUE));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.lighting.LayerLightSectionStorage
    public int getLightValue(final long blockNode) {
        return getLightValue(blockNode, false);
    }

    protected int getLightValue(long blockNode, final boolean updating) {
        long sectionNode = SectionPos.blockToSection(blockNode);
        int sectionY = SectionPos.y(sectionNode);
        SkyDataLayerStorageMap sections = updating ? (SkyDataLayerStorageMap) this.updatingSectionData : (SkyDataLayerStorageMap) this.visibleSectionData;
        int topSection = sections.topSections.get(SectionPos.getZeroNode(sectionNode));
        if (topSection == sections.currentLowestY || sectionY >= topSection) {
            if (updating && !lightOnInSection(sectionNode)) {
                return 0;
            }
            return 15;
        }
        DataLayer layer = getDataLayer((SkyLightSectionStorage) sections, sectionNode);
        if (layer == null) {
            blockNode = BlockPos.getFlatIndex(blockNode);
            while (layer == null) {
                sectionY++;
                if (sectionY >= topSection) {
                    return 15;
                }
                sectionNode = SectionPos.offset(sectionNode, Direction.UP);
                layer = getDataLayer((SkyLightSectionStorage) sections, sectionNode);
            }
        }
        return layer.get(SectionPos.sectionRelative(BlockPos.getX(blockNode)), SectionPos.sectionRelative(BlockPos.getY(blockNode)), SectionPos.sectionRelative(BlockPos.getZ(blockNode)));
    }

    @Override // net.minecraft.world.level.lighting.LayerLightSectionStorage
    protected void onNodeAdded(final long sectionNode) {
        int y = SectionPos.y(sectionNode);
        if (((SkyDataLayerStorageMap) this.updatingSectionData).currentLowestY > y) {
            ((SkyDataLayerStorageMap) this.updatingSectionData).currentLowestY = y;
            ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.defaultReturnValue(((SkyDataLayerStorageMap) this.updatingSectionData).currentLowestY);
        }
        long zeroNode = SectionPos.getZeroNode(sectionNode);
        int oldTop = ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.get(zeroNode);
        if (oldTop < y + 1) {
            ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.put(zeroNode, y + 1);
        }
    }

    @Override // net.minecraft.world.level.lighting.LayerLightSectionStorage
    protected void onNodeRemoved(final long sectionNode) {
        long newTopSection;
        long zeroNode = SectionPos.getZeroNode(sectionNode);
        int y = SectionPos.y(sectionNode);
        if (((SkyDataLayerStorageMap) this.updatingSectionData).topSections.get(zeroNode) == y + 1) {
            long j = sectionNode;
            while (true) {
                newTopSection = j;
                if (storingLightForSection(newTopSection) || !hasLightDataAtOrBelow(y)) {
                    break;
                }
                y--;
                j = SectionPos.offset(newTopSection, Direction.DOWN);
            }
            if (storingLightForSection(newTopSection)) {
                ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.put(zeroNode, y + 1);
            } else {
                ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.remove(zeroNode);
            }
        }
    }

    @Override // net.minecraft.world.level.lighting.LayerLightSectionStorage
    protected DataLayer createDataLayer(final long sectionNode) {
        DataLayer queuedLayer = (DataLayer) this.queuedSections.get(sectionNode);
        if (queuedLayer != null) {
            return queuedLayer;
        }
        int topSection = ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.get(SectionPos.getZeroNode(sectionNode));
        if (topSection == ((SkyDataLayerStorageMap) this.updatingSectionData).currentLowestY || SectionPos.y(sectionNode) >= topSection) {
            if (lightOnInSection(sectionNode)) {
                return new DataLayer(15);
            }
            return new DataLayer();
        }
        long offset = SectionPos.offset(sectionNode, Direction.UP);
        while (true) {
            long aboveSection = offset;
            DataLayer aboveData = getDataLayer(aboveSection, true);
            if (aboveData == null) {
                offset = SectionPos.offset(aboveSection, Direction.UP);
            } else {
                return repeatFirstLayer(aboveData);
            }
        }
    }

    private static DataLayer repeatFirstLayer(final DataLayer data) {
        if (data.isDefinitelyHomogenous()) {
            return data.copy();
        }
        byte[] input = data.getData();
        byte[] output = new byte[2048];
        for (int i = 0; i < 16; i++) {
            System.arraycopy(input, 0, output, i * 128, 128);
        }
        return new DataLayer(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean hasLightDataAtOrBelow(final int sectionY) {
        return sectionY >= ((SkyDataLayerStorageMap) this.updatingSectionData).currentLowestY;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isAboveData(final long sectionNode) {
        long zeroNode = SectionPos.getZeroNode(sectionNode);
        int topSection = ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.get(zeroNode);
        return topSection == ((SkyDataLayerStorageMap) this.updatingSectionData).currentLowestY || SectionPos.y(sectionNode) >= topSection;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getTopSectionY(final long zeroNode) {
        return ((SkyDataLayerStorageMap) this.updatingSectionData).topSections.get(zeroNode);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getBottomSectionY() {
        return ((SkyDataLayerStorageMap) this.updatingSectionData).currentLowestY;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/lighting/SkyLightSectionStorage$SkyDataLayerStorageMap.class */
    public static final class SkyDataLayerStorageMap extends DataLayerStorageMap<SkyDataLayerStorageMap> {
        private int currentLowestY;
        private final Long2IntOpenHashMap topSections;

        public SkyDataLayerStorageMap(final Long2ObjectOpenHashMap<DataLayer> map, final Long2IntOpenHashMap topSections, final int currentLowestY) {
            super(map);
            this.topSections = topSections;
            topSections.defaultReturnValue(currentLowestY);
            this.currentLowestY = currentLowestY;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.lighting.DataLayerStorageMap
        public SkyDataLayerStorageMap copy() {
            return new SkyDataLayerStorageMap(this.map.clone(), this.topSections.clone(), this.currentLowestY);
        }
    }
}
