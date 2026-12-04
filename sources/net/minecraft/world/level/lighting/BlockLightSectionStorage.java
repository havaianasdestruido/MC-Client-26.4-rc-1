package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/BlockLightSectionStorage.class */
public class BlockLightSectionStorage extends LayerLightSectionStorage<BlockDataLayerStorageMap> {
    /* JADX INFO: Access modifiers changed from: protected */
    public BlockLightSectionStorage(final LightChunkGetter chunkSource) {
        super(LightLayer.BLOCK, chunkSource, new BlockDataLayerStorageMap(new Long2ObjectOpenHashMap()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.lighting.LayerLightSectionStorage
    public int getLightValue(final long blockNode) {
        long sectionNode = SectionPos.blockToSection(blockNode);
        DataLayer layer = getDataLayer(sectionNode, false);
        if (layer == null) {
            return 0;
        }
        return layer.get(SectionPos.sectionRelative(BlockPos.getX(blockNode)), SectionPos.sectionRelative(BlockPos.getY(blockNode)), SectionPos.sectionRelative(BlockPos.getZ(blockNode)));
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/lighting/BlockLightSectionStorage$BlockDataLayerStorageMap.class */
    protected static final class BlockDataLayerStorageMap extends DataLayerStorageMap<BlockDataLayerStorageMap> {
        public BlockDataLayerStorageMap(final Long2ObjectOpenHashMap<DataLayer> map) {
            super(map);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.lighting.DataLayerStorageMap
        public BlockDataLayerStorageMap copy() {
            return new BlockDataLayerStorageMap(this.map.clone());
        }
    }
}
