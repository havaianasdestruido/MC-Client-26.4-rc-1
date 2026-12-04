package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.DataLayer;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/LayerLightEventListener.class */
public interface LayerLightEventListener extends LightEventListener {
    DataLayer getDataLayerData(final SectionPos pos);

    int getLightValue(final BlockPos pos);

    /* loaded from: client (1).jar:net/minecraft/world/level/lighting/LayerLightEventListener$DummyLightLayerEventListener.class */
    public enum DummyLightLayerEventListener implements LayerLightEventListener {
        INSTANCE;

        @Override // net.minecraft.world.level.lighting.LayerLightEventListener
        public DataLayer getDataLayerData(final SectionPos pos) {
            return null;
        }

        @Override // net.minecraft.world.level.lighting.LayerLightEventListener
        public int getLightValue(final BlockPos pos) {
            return 0;
        }

        @Override // net.minecraft.world.level.lighting.LightEventListener
        public void checkBlock(final BlockPos pos) {
        }

        @Override // net.minecraft.world.level.lighting.LightEventListener
        public boolean hasLightWork() {
            return false;
        }

        @Override // net.minecraft.world.level.lighting.LightEventListener
        public int runLightUpdates() {
            return 0;
        }

        @Override // net.minecraft.world.level.lighting.LightEventListener
        public void updateSectionStatus(final SectionPos pos, final boolean sectionEmpty) {
        }

        @Override // net.minecraft.world.level.lighting.LightEventListener
        public void setLightEnabled(final ChunkPos pos, final boolean enable) {
        }

        @Override // net.minecraft.world.level.lighting.LightEventListener
        public void propagateLightSources(final ChunkPos pos) {
        }
    }
}
