package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/PathTypeCache.class */
public class PathTypeCache {
    private static final int SIZE = 4096;
    private static final int MASK = 4095;
    private final long[] positions = new long[4096];
    private final PathType[] pathTypes = new PathType[4096];

    public PathType getOrCompute(final BlockGetter level, final BlockPos pos) {
        long key = pos.asLong();
        int index = index(key);
        PathType cachedPathType = get(index, key);
        if (cachedPathType != null) {
            return cachedPathType;
        }
        return compute(level, pos, index, key);
    }

    private PathType get(final int index, final long key) {
        if (this.positions[index] == key) {
            return this.pathTypes[index];
        }
        return null;
    }

    private PathType compute(final BlockGetter level, final BlockPos pos, final int index, final long key) {
        PathType pathType = WalkNodeEvaluator.getPathTypeFromState(level, pos);
        this.positions[index] = key;
        this.pathTypes[index] = pathType;
        return pathType;
    }

    public void invalidate(final BlockPos pos) {
        long key = pos.asLong();
        int index = index(key);
        if (this.positions[index] == key) {
            this.pathTypes[index] = null;
        }
    }

    private static int index(final long pos) {
        return ((int) HashCommon.mix(pos)) & MASK;
    }
}
