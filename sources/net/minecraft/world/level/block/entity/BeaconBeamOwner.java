package net.minecraft.world.level.block.entity;

import java.util.List;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BeaconBeamOwner.class */
public interface BeaconBeamOwner {
    List<Section> getBeamSections();

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BeaconBeamOwner$Section.class */
    public static class Section {
        private final int color;
        private int height = 1;

        public Section(final int color) {
            this.color = color;
        }

        public void increaseHeight() {
            this.height++;
        }

        public int getColor() {
            return this.color;
        }

        public int getHeight() {
            return this.height;
        }
    }
}
