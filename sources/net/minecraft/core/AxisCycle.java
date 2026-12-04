package net.minecraft.core;

import net.minecraft.core.Direction;

/* loaded from: client (1).jar:net/minecraft/core/AxisCycle.class */
public enum AxisCycle {
    NONE { // from class: net.minecraft.core.AxisCycle.1
        @Override // net.minecraft.core.AxisCycle
        public int cycle(final int x, final int y, final int z, final Direction.Axis axis) {
            return axis.choose(x, y, z);
        }

        @Override // net.minecraft.core.AxisCycle
        public double cycle(final double x, final double y, final double z, final Direction.Axis axis) {
            return axis.choose(x, y, z);
        }

        @Override // net.minecraft.core.AxisCycle
        public Direction.Axis cycle(final Direction.Axis axis) {
            return axis;
        }

        @Override // net.minecraft.core.AxisCycle
        public AxisCycle inverse() {
            return this;
        }
    },
    FORWARD { // from class: net.minecraft.core.AxisCycle.2
        @Override // net.minecraft.core.AxisCycle
        public int cycle(final int x, final int y, final int z, final Direction.Axis axis) {
            return axis.choose(z, x, y);
        }

        @Override // net.minecraft.core.AxisCycle
        public double cycle(final double x, final double y, final double z, final Direction.Axis axis) {
            return axis.choose(z, x, y);
        }

        @Override // net.minecraft.core.AxisCycle
        public Direction.Axis cycle(final Direction.Axis axis) {
            return AXIS_VALUES[Math.floorMod(axis.ordinal() + 1, 3)];
        }

        @Override // net.minecraft.core.AxisCycle
        public AxisCycle inverse() {
            return BACKWARD;
        }
    },
    BACKWARD { // from class: net.minecraft.core.AxisCycle.3
        @Override // net.minecraft.core.AxisCycle
        public int cycle(final int x, final int y, final int z, final Direction.Axis axis) {
            return axis.choose(y, z, x);
        }

        @Override // net.minecraft.core.AxisCycle
        public double cycle(final double x, final double y, final double z, final Direction.Axis axis) {
            return axis.choose(y, z, x);
        }

        @Override // net.minecraft.core.AxisCycle
        public Direction.Axis cycle(final Direction.Axis axis) {
            return AXIS_VALUES[Math.floorMod(axis.ordinal() - 1, 3)];
        }

        @Override // net.minecraft.core.AxisCycle
        public AxisCycle inverse() {
            return FORWARD;
        }
    };
    
    public static final Direction.Axis[] AXIS_VALUES = Direction.Axis.values();
    public static final AxisCycle[] VALUES = values();

    public abstract int cycle(final int x, final int y, final int z, final Direction.Axis axis);

    public abstract double cycle(final double x, final double y, final double z, final Direction.Axis axis);

    public abstract Direction.Axis cycle(final Direction.Axis axis);

    public abstract AxisCycle inverse();

    public static AxisCycle between(final Direction.Axis from, final Direction.Axis to) {
        return VALUES[Math.floorMod(to.ordinal() - from.ordinal(), 3)];
    }
}
