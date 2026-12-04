package net.minecraft.world.level.levelgen.densityfunction;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DistanceMetric.class */
public enum DistanceMetric implements StringRepresentable {
    EUCLIDEAN("euclidean"),
    EUCLIDEAN_SQUARED("euclidean_squared"),
    MANHATTAN("manhattan"),
    CHEBYSHEV("chebyshev");
    
    public static final Codec<DistanceMetric> CODEC = StringRepresentable.fromEnum(DistanceMetric::values);
    private final String name;

    DistanceMetric(final String name) {
        this.name = name;
    }

    public float compute(final float deltaX, final float deltaY, final float deltaZ) {
        switch (ordinal()) {
            case 0:
                return Mth.length(deltaX, deltaY, deltaZ);
            case 1:
                return Mth.lengthSquared(deltaX, deltaY, deltaZ);
            case 2:
                return Math.abs(deltaX) + Math.abs(deltaY) + Math.abs(deltaZ);
            case 3:
                return Math.max(Math.max(Math.abs(deltaX), Math.abs(deltaY)), Math.abs(deltaZ));
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public float compute(final float deltaX, final float deltaZ) {
        switch (ordinal()) {
            case 0:
                return Mth.length(deltaX, deltaZ);
            case 1:
                return Mth.lengthSquared(deltaX, deltaZ);
            case 2:
                return Math.abs(deltaX) + Math.abs(deltaZ);
            case 3:
                return Math.max(Math.abs(deltaX), Math.abs(deltaZ));
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
