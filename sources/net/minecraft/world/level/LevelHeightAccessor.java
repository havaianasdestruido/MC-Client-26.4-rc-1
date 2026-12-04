package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;

/* loaded from: client (1).jar:net/minecraft/world/level/LevelHeightAccessor.class */
public interface LevelHeightAccessor {
    int getHeight();

    int getMinY();

    default int getMaxY() {
        return (getMinY() + getHeight()) - 1;
    }

    default int getSectionsCount() {
        return (getMaxSectionY() - getMinSectionY()) + 1;
    }

    default int getMinSectionY() {
        return SectionPos.blockToSectionCoord(getMinY());
    }

    default int getMaxSectionY() {
        return SectionPos.blockToSectionCoord(getMaxY());
    }

    default boolean isInsideBuildHeight(final BlockPos pos) {
        return isInsideBuildHeight(pos.getY());
    }

    default boolean isInsideBuildHeight(final int blockY) {
        return blockY >= getMinY() && blockY <= getMaxY();
    }

    default boolean isOutsideBuildHeight(final BlockPos pos) {
        return isOutsideBuildHeight(pos.getY());
    }

    default boolean isOutsideBuildHeight(final int blockY) {
        return blockY < getMinY() || blockY > getMaxY();
    }

    default int getSectionIndex(final int blockY) {
        return getSectionIndexFromSectionY(SectionPos.blockToSectionCoord(blockY));
    }

    default int getSectionIndexFromSectionY(final int sectionY) {
        return sectionY - getMinSectionY();
    }

    default int getSectionYFromSectionIndex(final int sectionIndex) {
        return sectionIndex + getMinSectionY();
    }

    static LevelHeightAccessor create(final int minY, final int height) {
        return new LevelHeightAccessor() { // from class: net.minecraft.world.level.LevelHeightAccessor.1
            @Override // net.minecraft.world.level.LevelHeightAccessor
            public int getHeight() {
                return height;
            }

            @Override // net.minecraft.world.level.LevelHeightAccessor
            public int getMinY() {
                return minY;
            }
        };
    }
}
