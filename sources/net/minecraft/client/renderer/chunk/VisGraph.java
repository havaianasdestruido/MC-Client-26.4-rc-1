package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/VisGraph.class */
public class VisGraph {
    private static final int SIZE_IN_BITS = 4;
    private static final int LEN = 16;
    private static final int MASK = 15;
    private static final int SIZE = 4096;
    private static final int X_SHIFT = 0;
    private static final int Z_SHIFT = 4;
    private static final int Y_SHIFT = 8;
    private static final int INVALID_INDEX = -1;
    private final BitSet bitSet = new BitSet(4096);
    private int empty = 4096;
    private static final int DX = (int) Math.pow(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    private static final int DZ = (int) Math.pow(16.0d, 1.0d);
    private static final int DY = (int) Math.pow(16.0d, 2.0d);
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final int[] INDEX_OF_EDGES = (int[]) Util.make(new int[1352], map -> {
        int index = 0;
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    if (x == 0 || x == 15 || y == 0 || y == 15 || z == 0 || z == 15) {
                        int i = index;
                        index++;
                        map[i] = getIndex(x, y, z);
                    }
                }
            }
        }
    });

    public void setOpaque(final BlockPos pos) {
        this.bitSet.set(getIndex(pos), true);
        this.empty--;
    }

    private static int getIndex(final BlockPos pos) {
        return getIndex(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
    }

    private static int getIndex(final int x, final int y, final int z) {
        return (x << 0) | (y << 8) | (z << 4);
    }

    public VisibilitySet resolve() {
        int[] iArr;
        VisibilitySet visibilitySet = new VisibilitySet();
        if (4096 - this.empty < 256) {
            visibilitySet.setAll(true);
        } else if (this.empty == 0) {
            visibilitySet.setAll(false);
        } else {
            for (int i : INDEX_OF_EDGES) {
                if (!this.bitSet.get(i)) {
                    visibilitySet.add(floodFill(i));
                }
            }
        }
        return visibilitySet;
    }

    private Set<Direction> floodFill(final int startIndex) {
        Direction[] directionArr;
        Set<Direction> edges = EnumSet.noneOf(Direction.class);
        IntArrayFIFOQueue intArrayFIFOQueue = new IntArrayFIFOQueue();
        intArrayFIFOQueue.enqueue(startIndex);
        this.bitSet.set(startIndex, true);
        while (!intArrayFIFOQueue.isEmpty()) {
            int index = intArrayFIFOQueue.dequeueInt();
            addEdges(index, edges);
            for (Direction direction : DIRECTIONS) {
                int neighborIndex = getNeighborIndexAtFace(index, direction);
                if (neighborIndex >= 0 && !this.bitSet.get(neighborIndex)) {
                    this.bitSet.set(neighborIndex, true);
                    intArrayFIFOQueue.enqueue(neighborIndex);
                }
            }
        }
        return edges;
    }

    private void addEdges(final int index, final Set<Direction> edges) {
        int x = (index >> 0) & 15;
        if (x == 0) {
            edges.add(Direction.WEST);
        } else if (x == 15) {
            edges.add(Direction.EAST);
        }
        int y = (index >> 8) & 15;
        if (y == 0) {
            edges.add(Direction.DOWN);
        } else if (y == 15) {
            edges.add(Direction.UP);
        }
        int z = (index >> 4) & 15;
        if (z == 0) {
            edges.add(Direction.NORTH);
        } else if (z == 15) {
            edges.add(Direction.SOUTH);
        }
    }

    private int getNeighborIndexAtFace(final int index, final Direction direction) {
        switch (direction) {
            case DOWN:
                if (((index >> 8) & 15) == 0) {
                    return -1;
                }
                return index - DY;
            case UP:
                if (((index >> 8) & 15) == 15) {
                    return -1;
                }
                return index + DY;
            case NORTH:
                if (((index >> 4) & 15) == 0) {
                    return -1;
                }
                return index - DZ;
            case SOUTH:
                if (((index >> 4) & 15) == 15) {
                    return -1;
                }
                return index + DZ;
            case WEST:
                if (((index >> 0) & 15) == 0) {
                    return -1;
                }
                return index - DX;
            case EAST:
                if (((index >> 0) & 15) == 15) {
                    return -1;
                }
                return index + DX;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
