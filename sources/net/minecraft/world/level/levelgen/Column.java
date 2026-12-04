package net.minecraft.world.level.levelgen;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Column.class */
public abstract class Column {
    public abstract OptionalInt getCeiling();

    public abstract OptionalInt getFloor();

    public abstract OptionalInt getHeight();

    public static Range around(final int lowest, final int highest) {
        return new Range(lowest - 1, highest + 1);
    }

    public static Range inside(final int floor, final int ceiling) {
        return new Range(floor, ceiling);
    }

    public static Column below(final int ceiling) {
        return new Ray(ceiling, false);
    }

    public static Column fromHighest(final int highest) {
        return new Ray(highest + 1, false);
    }

    public static Column above(final int floor) {
        return new Ray(floor, true);
    }

    public static Column fromLowest(final int lowest) {
        return new Ray(lowest - 1, true);
    }

    public static Column line() {
        return Line.INSTANCE;
    }

    public static Column create(final OptionalInt floor, final OptionalInt ceiling) {
        if (floor.isPresent() && ceiling.isPresent()) {
            return inside(floor.getAsInt(), ceiling.getAsInt());
        }
        if (floor.isPresent()) {
            return above(floor.getAsInt());
        }
        if (ceiling.isPresent()) {
            return below(ceiling.getAsInt());
        }
        return line();
    }

    public Column withFloor(final OptionalInt floor) {
        return create(floor, getCeiling());
    }

    public Column withCeiling(final OptionalInt ceiling) {
        return create(getFloor(), ceiling);
    }

    public static Optional<Column> scan(final LevelSimulatedReader level, final BlockPos pos, final int searchRange, final Predicate<BlockState> insideColumn, final Predicate<BlockState> validEdge) {
        BlockPos.MutableBlockPos mutablePos = pos.mutable();
        if (!level.isStateAtPosition(pos, insideColumn)) {
            return Optional.empty();
        }
        int nearestEmptyY = pos.getY();
        OptionalInt ceiling = scanDirection(level, searchRange, insideColumn, validEdge, mutablePos, nearestEmptyY, Direction.UP);
        OptionalInt floor = scanDirection(level, searchRange, insideColumn, validEdge, mutablePos, nearestEmptyY, Direction.DOWN);
        return Optional.of(create(floor, ceiling));
    }

    private static OptionalInt scanDirection(final LevelSimulatedReader level, final int searchRange, final Predicate<BlockState> insideColumn, final Predicate<BlockState> validEdge, final BlockPos.MutableBlockPos mutablePos, final int nearestEmptyY, final Direction direction) {
        mutablePos.setY(nearestEmptyY);
        for (int i = 1; i < searchRange && level.isStateAtPosition(mutablePos, insideColumn); i++) {
            mutablePos.move(direction);
        }
        return level.isStateAtPosition(mutablePos, validEdge) ? OptionalInt.of(mutablePos.getY()) : OptionalInt.empty();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Column$Range.class */
    public static final class Range extends Column {
        private final int floor;
        private final int ceiling;

        public Range(final int floor, final int ceiling) {
            this.floor = floor;
            this.ceiling = ceiling;
            if (height() < 0) {
                throw new IllegalArgumentException("Column of negative height: " + String.valueOf(this));
            }
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getCeiling() {
            return OptionalInt.of(this.ceiling);
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getFloor() {
            return OptionalInt.of(this.floor);
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getHeight() {
            return OptionalInt.of(height());
        }

        public int ceiling() {
            return this.ceiling;
        }

        public int floor() {
            return this.floor;
        }

        public int height() {
            return (this.ceiling - this.floor) - 1;
        }

        public String toString() {
            return "C(" + this.ceiling + "-" + this.floor + ")";
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Column$Line.class */
    public static final class Line extends Column {
        private static final Line INSTANCE = new Line();

        private Line() {
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getCeiling() {
            return OptionalInt.empty();
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getFloor() {
            return OptionalInt.empty();
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getHeight() {
            return OptionalInt.empty();
        }

        public String toString() {
            return "C(-)";
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Column$Ray.class */
    public static final class Ray extends Column {
        private final int edge;
        private final boolean pointingUp;

        public Ray(final int edge, final boolean pointingUp) {
            this.edge = edge;
            this.pointingUp = pointingUp;
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getCeiling() {
            return this.pointingUp ? OptionalInt.empty() : OptionalInt.of(this.edge);
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getFloor() {
            return this.pointingUp ? OptionalInt.of(this.edge) : OptionalInt.empty();
        }

        @Override // net.minecraft.world.level.levelgen.Column
        public OptionalInt getHeight() {
            return OptionalInt.empty();
        }

        public String toString() {
            return this.pointingUp ? "C(" + this.edge + "-)" : "C(-" + this.edge + ")";
        }
    }
}
