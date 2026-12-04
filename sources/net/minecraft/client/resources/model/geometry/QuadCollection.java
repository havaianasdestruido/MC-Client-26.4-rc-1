package net.minecraft.client.resources.model.geometry;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.runtime.SwitchBootstraps;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.Direction;

/* loaded from: client (1).jar:net/minecraft/client/resources/model/geometry/QuadCollection.class */
public class QuadCollection {
    public static final QuadCollection EMPTY = new QuadCollection(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    private static final int FLAGS_NOT_COMPUTED = -1;
    private final List<BakedQuad> all;
    private final List<BakedQuad> unculled;
    private final List<BakedQuad> north;
    private final List<BakedQuad> south;
    private final List<BakedQuad> east;
    private final List<BakedQuad> west;
    private final List<BakedQuad> up;
    private final List<BakedQuad> down;
    private int materialFlags = -1;

    private QuadCollection(final List<BakedQuad> all, final List<BakedQuad> unculled, final List<BakedQuad> north, final List<BakedQuad> south, final List<BakedQuad> east, final List<BakedQuad> west, final List<BakedQuad> up, final List<BakedQuad> down) {
        this.all = all;
        this.unculled = unculled;
        this.north = north;
        this.south = south;
        this.east = east;
        this.west = west;
        this.up = up;
        this.down = down;
    }

    private static int computeMaterialFlags(final List<BakedQuad> quads) {
        int flags = 0;
        for (BakedQuad quad : quads) {
            flags |= quad.materialInfo().flags();
        }
        return flags;
    }

    public List<BakedQuad> getQuads(final Direction direction) {
        switch ((int) SwitchBootstraps.enumSwitch(MethodHandles.lookup(), "enumSwitch", MethodType.methodType(Integer.TYPE, Direction.class, Integer.TYPE), "NORTH", "SOUTH", "EAST", "WEST", "UP", "DOWN").dynamicInvoker().invoke(direction, 0) /* invoke-custom */) {
            case -1:
                return this.unculled;
            case 0:
                return this.north;
            case 1:
                return this.south;
            case 2:
                return this.east;
            case 3:
                return this.west;
            case 4:
                return this.up;
            case 5:
                return this.down;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public List<BakedQuad> getAll() {
        return this.all;
    }

    public int materialFlags() {
        if (this.materialFlags == -1) {
            this.materialFlags = computeMaterialFlags(this.all);
        }
        return this.materialFlags;
    }

    public boolean hasMaterialFlag(final int flag) {
        return (materialFlags() & flag) != 0;
    }

    /* loaded from: client (1).jar:net/minecraft/client/resources/model/geometry/QuadCollection$Builder.class */
    public static class Builder {
        private final ImmutableList.Builder<BakedQuad> unculledFaces = ImmutableList.builder();
        private final Multimap<Direction, BakedQuad> culledFaces = ArrayListMultimap.create();

        public Builder addCulledFace(final Direction direction, final BakedQuad quad) {
            this.culledFaces.put(direction, quad);
            return this;
        }

        public Builder addUnculledFace(final BakedQuad quad) {
            this.unculledFaces.add(quad);
            return this;
        }

        public Builder addAll(final QuadCollection quadCollection) {
            this.culledFaces.putAll(Direction.UP, quadCollection.up);
            this.culledFaces.putAll(Direction.DOWN, quadCollection.down);
            this.culledFaces.putAll(Direction.NORTH, quadCollection.north);
            this.culledFaces.putAll(Direction.SOUTH, quadCollection.south);
            this.culledFaces.putAll(Direction.EAST, quadCollection.east);
            this.culledFaces.putAll(Direction.WEST, quadCollection.west);
            this.unculledFaces.addAll(quadCollection.unculled);
            return this;
        }

        private static QuadCollection createFromSublists(final List<BakedQuad> all, final int unculledCount, final int northCount, final int southCount, final int eastCount, final int westCount, final int upCount, final int downCount) {
            int index = 0 + unculledCount;
            List<BakedQuad> unculled = all.subList(0, index);
            int index2 = index + northCount;
            List<BakedQuad> north = all.subList(index, index2);
            int index3 = index2 + southCount;
            List<BakedQuad> south = all.subList(index2, index3);
            int index4 = index3 + eastCount;
            List<BakedQuad> east = all.subList(index3, index4);
            int index5 = index4 + westCount;
            List<BakedQuad> west = all.subList(index4, index5);
            int index6 = index5 + upCount;
            List<BakedQuad> up = all.subList(index5, index6);
            List<BakedQuad> down = all.subList(index6, index6 + downCount);
            return new QuadCollection(all, unculled, north, south, east, west, up, down);
        }

        public QuadCollection build() {
            ImmutableList<BakedQuad> unculledFaces = this.unculledFaces.build();
            if (this.culledFaces.isEmpty()) {
                if (unculledFaces.isEmpty()) {
                    return QuadCollection.EMPTY;
                }
                return new QuadCollection(unculledFaces, unculledFaces, List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
            }
            ImmutableList.Builder<BakedQuad> quads = ImmutableList.builder();
            quads.addAll(unculledFaces);
            Collection<BakedQuad> north = this.culledFaces.get(Direction.NORTH);
            quads.addAll(north);
            Collection<BakedQuad> south = this.culledFaces.get(Direction.SOUTH);
            quads.addAll(south);
            Collection<BakedQuad> east = this.culledFaces.get(Direction.EAST);
            quads.addAll(east);
            Collection<BakedQuad> west = this.culledFaces.get(Direction.WEST);
            quads.addAll(west);
            Collection<BakedQuad> up = this.culledFaces.get(Direction.UP);
            quads.addAll(up);
            Collection<BakedQuad> down = this.culledFaces.get(Direction.DOWN);
            quads.addAll(down);
            return createFromSublists(quads.build(), unculledFaces.size(), north.size(), south.size(), east.size(), west.size(), up.size(), down.size());
        }
    }
}
